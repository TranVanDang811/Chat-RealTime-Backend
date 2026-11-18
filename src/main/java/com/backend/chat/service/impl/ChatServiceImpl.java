package com.backend.chat.service.impl;

import com.backend.chat.common.enums.ChatRoomType;
import com.backend.chat.common.enums.MessageType;
import com.backend.chat.common.exception.AppException;
import com.backend.chat.common.exception.ErrorCode;
import com.backend.chat.dto.*;
import com.backend.chat.entity.*;
import com.backend.chat.repository.*;
import com.backend.chat.service.ChatService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ChatServiceImpl implements ChatService {

    private final ChatRoomRepository chatRoomRepository;
    private final MessageRepository messageRepository;
    private final MessageStatusRepository messageStatusRepository;
    private final UserRepository userRepository;
    private final SimpMessagingTemplate messagingTemplate;
    private final ChatSummaryRepository chatSummaryRepository;
    @Override
    public ChatRoomResponse addMembersToRoom(String roomId, List<String> memberIds, String requesterId) {

        ChatRoom room = chatRoomRepository.findByRoomId(roomId);
        if (room == null) throw new AppException(ErrorCode.ROOM_NOT_FOUND);

        if (room.getType() == ChatRoomType.PRIVATE)
            throw new AppException(ErrorCode.CANNOT_ADD_MEMBER_TO_PRIVATE_ROOM);

        if (!room.getMemberIds().contains(requesterId))
            throw new  AppException(ErrorCode.NOT_IN_ROOM);

        // Chỉ thêm người chưa có trong nhóm
        List<String> toAdd = memberIds.stream()
                .filter(id -> !room.getMemberIds().contains(id))
                .toList();

        if (toAdd.isEmpty()) throw new AppException(ErrorCode.ALL_USERS_ALREADY_IN_ROOM);

        room.getMemberIds().addAll(toAdd);
        ChatRoom saved = chatRoomRepository.save(room);

        // Load userMap để build response
        Map<String, User> userMap = userRepository.findAllById(saved.getMemberIds())
                .stream()
                .collect(Collectors.toMap(User::getId, u -> u));

        ChatRoomResponse response = toRoomResponse(saved, requesterId, userMap);

        toAdd.forEach(userId -> {
            Map<String, Object> payload = Map.of("type", "NEW_ROOM", "data", response);
            messagingTemplate.convertAndSendToUser(userId, "/queue/notifications", payload);
            messagingTemplate.convertAndSend("/topic/user/" + userId + "/notifications", payload);
        });

        saved.getMemberIds().stream()
                .filter(id -> !toAdd.contains(id))
                .forEach(userId -> {
                    Map<String, Object> payload = Map.of("type", "ROOM_UPDATED", "data", response);
                    messagingTemplate.convertAndSendToUser(userId, "/queue/notifications", payload);
                    messagingTemplate.convertAndSend("/topic/user/" + userId + "/notifications", payload);
                });

        return response;
    }
    // ================= CREATE PRIVATE =================
    @Override
    public ChatRoomResponse createPrivateRoom(String userA, String userB) {

        List<ChatRoom> rooms = chatRoomRepository.findByMemberIdsContaining(userA);

        for (ChatRoom r : rooms) {
            if (r.getMemberIds().contains(userB)
                    && r.getType() == ChatRoomType.PRIVATE) {
                Map<String, User> userMap = userRepository.findAllById(r.getMemberIds())
                        .stream()
                        .collect(Collectors.toMap(User::getId, u -> u));
                return toRoomResponse(r, userA, userMap);
            }
        }

        ChatRoom room = ChatRoom.builder()
                .roomId(UUID.randomUUID().toString())
                .type(ChatRoomType.PRIVATE)
                .memberIds(new HashSet<>(Set.of(userA, userB)))
                .createdAt(LocalDateTime.now())
                .build();

        ChatRoom saved = chatRoomRepository.save(room);
        Map<String, User> userMap = userRepository.findAllById(saved.getMemberIds())
                .stream()
                .collect(Collectors.toMap(User::getId, u -> u));

        return toRoomResponse(saved, userA, userMap);
    }

    // ================= CREATE GROUP =================
    @Override
    public ChatRoomResponse createGroup(CreateRoomRequest request, String creatorId) {

        Set<String> members = new HashSet<>(request.getMemberIds());
        members.add(creatorId);

        ChatRoom room = ChatRoom.builder()
                .roomId(UUID.randomUUID().toString())
                .roomName(request.getRoomName())
                .type(ChatRoomType.GROUP)
                .memberIds(members)
                .createdAt(LocalDateTime.now())
                .build();

        ChatRoom saved = chatRoomRepository.save(room);

        Map<String, User> userMap = userRepository.findAllById(members)
                .stream()
                .collect(Collectors.toMap(User::getId, u -> u));

        ChatRoomResponse response = toRoomResponse(saved, creatorId, userMap);

        members.stream()
                .filter(id -> !id.equals(creatorId))
                .forEach(userId -> {
                    Map<String, Object> payload = Map.of("type", "NEW_ROOM", "data", response);
                    messagingTemplate.convertAndSendToUser(userId, "/queue/notifications", payload);
                    messagingTemplate.convertAndSend("/topic/user/" + userId + "/notifications", payload);
                });

        return response;
    }

    // ================= SEND MESSAGE =================
    @Override
    public MessageResponse sendMessage(String senderId, SendMessageRequest request) {

        ChatRoom room = chatRoomRepository.findByRoomId(request.getRoomId());
        if (room == null) throw new AppException(ErrorCode.ROOM_NOT_FOUND);
        if (!room.getMemberIds().contains(senderId)) throw new AppException(ErrorCode.NOT_IN_ROOM);

        Message message = Message.builder()
                .roomId(request.getRoomId())
                .senderId(senderId)
                .content(request.getContent())
                .type(parseType(request.getType()))
                .createdAt(LocalDateTime.now())
                .build();

        Message saved = messageRepository.save(message);

        room.setLastMessageId(saved.getId());
        room.setLastMessageAt(saved.getCreatedAt());
        chatRoomRepository.save(room);

        messageStatusRepository.save(
                MessageStatus.builder()
                        .messageId(saved.getId())
                        .userId(senderId)
                        .isSeen(true)
                        .build()
        );

        return toResponse(saved, senderId, Map.of(), request.getTempId());
    }

    // ================= GET MESSAGES =================
    @Override
    public List<MessageResponse> getMessages(String roomId, int page, int size, String userId) {

        Pageable pageable = PageRequest.of(page, size);

        List<Message> messages = messageRepository
                .findByRoomIdOrderByCreatedAtDesc(roomId, pageable);

        // load users 1 lần
        Set<String> userIds = messages.stream()
                .map(Message::getSenderId)
                .collect(Collectors.toSet());

        Map<String, User> userMap = userRepository.findAllById(userIds)
                .stream()
                .collect(Collectors.toMap(User::getId, u -> u));

        return messages.stream()
                .sorted(Comparator.comparing(Message::getCreatedAt))
                .map(msg -> toResponse(msg, userId, userMap, null))
                .toList();
    }

    // ================= GET ROOMS =================
    @Override
    public List<ChatRoomResponse> getRooms(String userId) {

        List<ChatRoom> rooms = chatRoomRepository.findByMemberIdsContaining(userId);

        Set<String> allUserIds = rooms.stream()
                .flatMap(r -> r.getMemberIds().stream())
                .collect(Collectors.toSet());

        Map<String, User> userMap = userRepository.findAllById(allUserIds)
                .stream()
                .collect(Collectors.toMap(User::getId, u -> u));

        return rooms.stream()
                .map(room -> toRoomResponse(room, userId, userMap))
                .toList();
    }

    // ================= UPDATE ROOM NAME =================
    @Override
    public ChatRoomResponse updateRoomName(String roomId, String userId, String newName) {

        ChatRoom room = chatRoomRepository.findByRoomId(roomId);
        if (room == null) throw new AppException(ErrorCode.ROOM_NOT_FOUND);

        if (room.getType() == ChatRoomType.PRIVATE)
            throw new AppException(ErrorCode.CANNOT_RENAME_PRIVATE_ROOM);

        if (!room.getMemberIds().contains(userId))
            throw new AppException(ErrorCode.NOT_IN_ROOM);

        room.setRoomName(newName);
        ChatRoom saved = chatRoomRepository.save(room);

        Map<String, User> userMap = userRepository.findAllById(saved.getMemberIds())
                .stream()
                .collect(Collectors.toMap(User::getId, u -> u));

        return toRoomResponse(saved, userId, userMap);
    }

    // ================= UPDATE NICKNAME =================
    @Override
    public ChatRoomResponse updateNickname(String roomId, String requesterId, String targetUserId, String nickname) {
        ChatRoom room = chatRoomRepository.findByRoomId(roomId);
        if (room == null) throw new AppException(ErrorCode.ROOM_NOT_FOUND);

        if (!room.getMemberIds().contains(requesterId))
            throw new AppException(ErrorCode.NOT_IN_ROOM);

        if (!room.getMemberIds().contains(targetUserId))
            throw new AppException(ErrorCode.INVALID_REQUEST);

        if (room.getNicknames() == null) {
            room.setNicknames(new HashMap<>());
        }

        if (nickname != null && !nickname.trim().isEmpty()) {
            room.getNicknames().put(targetUserId, nickname.trim());
        } else {
            room.getNicknames().remove(targetUserId);
        }

        ChatRoom saved = chatRoomRepository.save(room);

        Map<String, User> userMap = userRepository.findAllById(saved.getMemberIds())
                .stream()
                .collect(Collectors.toMap(User::getId, u -> u));

        ChatRoomResponse response = toRoomResponse(saved, requesterId, userMap);

        // Notify other room members via WebSocket notifications
        saved.getMemberIds().stream()
                .filter(id -> !id.equals(requesterId))
                .forEach(userId -> {
                    Map<String, Object> payload = Map.of(
                            "type", "NICKNAME_UPDATED",
                            "data", response
                    );
                    messagingTemplate.convertAndSend(
                            "/topic/user/" + userId + "/notifications",
                            payload
                    );
                });

        return response;
    }

    // ================= RECALL MESSAGE =================
    @Override
    public MessageResponse recallMessage(String messageId, String userId) {
        Message message = messageRepository.findById(messageId)
                .orElseThrow(() -> new AppException(ErrorCode.MESSAGE_NOT_FOUND));

        if (!message.getSenderId().equals(userId)) {
            throw new AppException(ErrorCode.NOT_MESSAGE_SENDER);
        }

        if (message.getCreatedAt() != null) {
            long hours = java.time.Duration.between(message.getCreatedAt(), LocalDateTime.now()).toHours();
            if (hours >= 24) {
                throw new AppException(ErrorCode.MESSAGE_RECALL_EXPIRED);
            }
        }

        message.setIsRecalled(true);
        message.setContent("Tin nhắn đã được thu hồi");
        Message saved = messageRepository.save(message);

        // Invalidate cached AI summary since dialogue content has changed
        try {
            chatSummaryRepository.deleteByRoomId(saved.getRoomId());
        } catch (Exception ignored) {}

        User user = userRepository.findById(saved.getSenderId()).orElse(null);

        MessageResponse response = MessageResponse.builder()
                .id(saved.getId())
                .roomId(saved.getRoomId())
                .senderId(saved.getSenderId())
                .senderName(user != null ? user.getFullName() : "Unknown")
                .senderAvatar(user != null ? user.getAvatar() : null)
                .content(saved.getContent())
                .type(saved.getType().name())
                .isMine(true)
                .isRecalled(true)
                .createdAt(saved.getCreatedAt())
                .build();

        // Broadcast to WebSocket room channel
        messagingTemplate.convertAndSend("/topic/room/" + saved.getRoomId(), response);

        // Also broadcast notification to room members
        ChatRoom room = chatRoomRepository.findByRoomId(saved.getRoomId());
        if (room != null) {
            room.getMemberIds().forEach(memberId -> {
                Map<String, Object> notification = Map.of(
                        "type", "MESSAGE_RECALLED",
                        "data", response
                );
                messagingTemplate.convertAndSend(
                        "/topic/user/" + memberId + "/notifications",
                        notification
                );
            });
        }

        return response;
    }

    // ================= SEEN =================
    @Override
    public void markAsSeen(String roomId, String userId) {

        List<Message> messages = messageRepository
                .findByRoomIdOrderByCreatedAtDesc(roomId, PageRequest.of(0, 50));

        if (messages.isEmpty()) return;

        List<String> messageIds = messages.stream().map(Message::getId).toList();
        Set<String> alreadySeenIds = messageStatusRepository
                .findByMessageIdInAndUserId(messageIds, userId)
                .stream()
                .map(MessageStatus::getMessageId)
                .collect(Collectors.toSet());

        List<MessageStatus> batch = messages.stream()
                .filter(msg -> !alreadySeenIds.contains(msg.getId()))
                .map(msg -> MessageStatus.builder()
                        .messageId(msg.getId())
                        .userId(userId)
                        .isSeen(true)
                        .updatedAt(LocalDateTime.now())
                        .build())
                .toList();

        if (!batch.isEmpty()) {
            messageStatusRepository.saveAll(batch); // ✅ batch insert
        }
    }

    // ================= UNREAD =================
    private int countUnread(String roomId, String userId) {
        List<Message> messages = messageRepository
                .findByRoomIdOrderByCreatedAtDesc(roomId, PageRequest.of(0, 50));

        List<String> messageIds = messages.stream()
                .filter(m -> !m.getSenderId().equals(userId))
                .map(Message::getId)
                .toList();

        if (messageIds.isEmpty()) return 0;

        Set<String> seenIds = messageStatusRepository
                .findByMessageIdInAndUserId(messageIds, userId) // 1 query duy nhất
                .stream()
                .map(MessageStatus::getMessageId)
                .collect(Collectors.toSet());

        return (int) messageIds.stream()
                .filter(id -> !seenIds.contains(id))
                .count();
    }

    // ================= MAPPER =================
    private ChatRoomResponse toRoomResponse(
            ChatRoom room,
            String currentUserId,
            Map<String, User> userMap
    ) {

        List<ChatMemberResponse> members = room.getMemberIds().stream()
                .map(id -> {
                    User u = userMap.get(id);
                    String nickname = room.getNicknames() != null ? room.getNicknames().get(id) : null;
                    return ChatMemberResponse.builder()
                            .id(id)
                            .username(u != null ? u.getUsername() : "Unknown")
                            .fullName(u != null ? u.getFullName() : "Unknown")
                            .nickname(nickname)
                            .avatar(u != null ? u.getAvatar() : null)
                            .status(u != null && u.getStatus() != null
                                    ? u.getStatus().name()
                                    : "OFFLINE")
                            .build();
                })
                .toList();

        Message last = null;
        if (room.getLastMessageId() != null) {
            last = messageRepository.findById(room.getLastMessageId()).orElse(null);
        }
        String lastMessageText = null;
        if (last != null) {
            lastMessageText = Boolean.TRUE.equals(last.getIsRecalled())
                    ? "Tin nhắn đã được thu hồi"
                    : last.getContent();
        }

        return ChatRoomResponse.builder()
                .roomId(room.getRoomId())
                .roomName(buildRoomName(room, currentUserId, userMap))
                .type(room.getType().name())
                .members(members)
                .lastMessage(lastMessageText)
                .lastMessageTime(room.getLastMessageAt())
                .unreadCount(countUnread(room.getRoomId(), currentUserId))
                .build();
    }

    private MessageResponse toResponse(
            Message message,
            String currentUserId,
            Map<String, User> userMap,
            String tempId
    ) {

        User user = userMap.get(message.getSenderId());
        boolean isRecalled = Boolean.TRUE.equals(message.getIsRecalled());
        String displayContent = isRecalled ? "Tin nhắn đã được thu hồi" : message.getContent();

        return MessageResponse.builder()
                .id(message.getId())
                .tempId(tempId)
                .roomId(message.getRoomId())
                .senderId(message.getSenderId())
                .senderName(user != null ? user.getFullName() : "Unknown")
                .senderAvatar(user != null ? user.getAvatar() : null)
                .content(displayContent)
                .type(message.getType().name())
                .isMine(message.getSenderId().equals(currentUserId))
                .isRecalled(isRecalled)
                .createdAt(message.getCreatedAt())
                .build();
    }

    private MessageType parseType(String type) {
        try {
            return type != null ? MessageType.valueOf(type) : MessageType.TEXT;
        } catch (Exception e) {
            return MessageType.TEXT;
        }
    }

    private String buildRoomName(ChatRoom room, String currentUserId, Map<String, User> userMap) {

        if (room.getType() == ChatRoomType.GROUP &&
                room.getRoomName() != null &&
                !room.getRoomName().isBlank()) {
            return room.getRoomName();
        }

        if (room.getType() == ChatRoomType.PRIVATE) {
            return room.getMemberIds().stream()
                    .filter(id -> !id.equals(currentUserId))
                    .findFirst()
                    .map(id -> userMap.get(id) != null
                            ? userMap.get(id).getUsername()
                            : "Unknown")
                    .orElse("Unknown");
        }

        return room.getMemberIds().stream()
                .filter(id -> !id.equals(currentUserId))
                .map(id -> userMap.get(id) != null
                        ? userMap.get(id).getUsername()
                        : "Unknown")
                .reduce((a, b) -> a + ", " + b)
                .orElse("Group");
    }
}