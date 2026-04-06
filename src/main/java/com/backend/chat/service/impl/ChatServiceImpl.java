package com.backend.chat.service.impl;

import com.backend.chat.common.enums.ChatRoomType;
import com.backend.chat.common.enums.MessageType;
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
    @Override
    public ChatRoomResponse addMembersToRoom(String roomId, List<String> memberIds, String requesterId) {

        ChatRoom room = chatRoomRepository.findByRoomId(roomId);
        if (room == null) throw new RuntimeException("Room not found");

        if (room.getType() == ChatRoomType.PRIVATE)
            throw new RuntimeException("Cannot add members to private chat");

        if (!room.getMemberIds().contains(requesterId))
            throw new RuntimeException("Not in room");

        // Chỉ thêm người chưa có trong nhóm
        List<String> toAdd = memberIds.stream()
                .filter(id -> !room.getMemberIds().contains(id))
                .toList();

        if (toAdd.isEmpty()) throw new RuntimeException("All users already in room");

        room.getMemberIds().addAll(toAdd);
        ChatRoom saved = chatRoomRepository.save(room);

        // Load userMap để build response
        Map<String, User> userMap = userRepository.findAllById(saved.getMemberIds())
                .stream()
                .collect(Collectors.toMap(User::getId, u -> u));

        ChatRoomResponse response = toRoomResponse(saved, requesterId, userMap);

        // Broadcast room mới tới từng member được thêm vào
        toAdd.forEach(userId ->
                messagingTemplate.convertAndSend(
                        "/topic/user/" + userId + "/rooms",
                        response
                )
        );

        // Broadcast cập nhật room tới các member cũ
        saved.getMemberIds().stream()
                .filter(id -> !toAdd.contains(id))
                .forEach(userId ->
                        messagingTemplate.convertAndSend(
                                "/topic/user/" + userId + "/rooms",
                                response
                        )
                );

        return response;
    }
    // ================= CREATE PRIVATE =================
    @Override
    public ChatRoomResponse createPrivateRoom(String userA, String userB) {

        List<ChatRoom> rooms = chatRoomRepository.findByMemberIdsContaining(userA);

        for (ChatRoom r : rooms) {
            if (r.getMemberIds().contains(userB)
                    && r.getType() == ChatRoomType.PRIVATE) {
                return toRoomResponse(r, userA, Map.of());
            }
        }

        ChatRoom room = ChatRoom.builder()
                .roomId(UUID.randomUUID().toString())
                .type(ChatRoomType.PRIVATE)
                .memberIds(new HashSet<>(Set.of(userA, userB)))
                .createdAt(LocalDateTime.now())
                .build();

        return toRoomResponse(chatRoomRepository.save(room), userA, Map.of());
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

        // ✅ Broadcast tới tất cả member trừ creator (creator đã có qua REST response)
        members.stream()
                .filter(id -> !id.equals(creatorId))
                .forEach(userId ->
                        messagingTemplate.convertAndSend(
                                "/topic/user/" + userId + "/rooms",
                                response
                        )
                );

        return response;
    }

    // ================= SEND MESSAGE =================
    @Override
    public MessageResponse sendMessage(String senderId, SendMessageRequest request) {

        ChatRoom room = chatRoomRepository.findByRoomId(request.getRoomId());
        if (room == null) throw new RuntimeException("Room not found");
        if (!room.getMemberIds().contains(senderId)) throw new RuntimeException("Not in room");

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

        // 🔥 QUAN TRỌNG: truyền tempId xuống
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
        if (room == null) throw new RuntimeException("Room not found");

        if (room.getType() == ChatRoomType.PRIVATE)
            throw new RuntimeException("Cannot rename private chat");

        if (!room.getMemberIds().contains(userId))
            throw new RuntimeException("Not in room");

        room.setRoomName(newName);

        return toRoomResponse(chatRoomRepository.save(room), userId, Map.of());
    }

    // ================= SEEN =================
    @Override
    public void markAsSeen(String roomId, String userId) {

        List<Message> messages = messageRepository
                .findByRoomIdOrderByCreatedAtDesc(roomId, PageRequest.of(0, 50));

        List<MessageStatus> batch = new ArrayList<>();

        for (Message msg : messages) {
            if (messageStatusRepository
                    .findByMessageIdAndUserId(msg.getId(), userId)
                    .isEmpty()) {

                batch.add(
                        MessageStatus.builder()
                                .messageId(msg.getId())
                                .userId(userId)
                                .isSeen(true)
                                .build()
                );
            }
        }

        messageStatusRepository.saveAll(batch); // ✅ batch insert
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
                    return ChatMemberResponse.builder()
                            .id(id)
                            .username(u != null ? u.getUsername() : "Unknown")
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

        return ChatRoomResponse.builder()
                .roomId(room.getRoomId())
                .roomName(buildRoomName(room, currentUserId, userMap))
                .type(room.getType().name())
                .members(members)
                .lastMessage(last != null ? last.getContent() : null)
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

        return MessageResponse.builder()
                .id(message.getId())
                .tempId(tempId)
                .roomId(message.getRoomId())
                .senderId(message.getSenderId())
                .senderName(user != null ? user.getUsername() : "Unknown")
                .senderAvatar(user != null ? user.getAvatar() : null)
                .content(message.getContent())
                .type(message.getType().name())
                .isMine(message.getSenderId().equals(currentUserId))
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