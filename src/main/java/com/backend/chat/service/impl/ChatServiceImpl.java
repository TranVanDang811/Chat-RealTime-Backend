package com.backend.chat.service.impl;

import com.backend.chat.common.enums.ChatRoomType;
import com.backend.chat.common.enums.MemberRole;
import com.backend.chat.common.enums.MessageType;
import com.backend.chat.dto.ChatRoomResponse;
import com.backend.chat.dto.CreateRoomRequest;
import com.backend.chat.dto.MessageResponse;
import com.backend.chat.dto.SendMessageRequest;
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

@Service
@RequiredArgsConstructor
public class ChatServiceImpl implements ChatService {

    private final ChatRoomRepository chatRoomRepository;
    private final MessageRepository messageRepository;
    private final MessageStatusRepository messageStatusRepository;
    private final UserRepository userRepository;
    private final SimpMessagingTemplate messagingTemplate;

    // ================= CREATE PRIVATE =================
    @Override
    public ChatRoom createPrivateRoom(String userA, String userB) {

        List<ChatRoom> rooms = chatRoomRepository.findByMemberIdsContaining(userA);

        for (ChatRoom r : rooms) {
            if (r.getMemberIds().contains(userB)
                    && r.getType() == ChatRoomType.PRIVATE) {
                return r;
            }
        }

        ChatRoom room = ChatRoom.builder()
                .roomId(UUID.randomUUID().toString())
                .type(ChatRoomType.PRIVATE)
                .memberIds(Set.of(userA, userB))
                .createdAt(LocalDateTime.now())
                .build();
        System.out.println("USER A: " + userA);
        System.out.println("USER B: " + userB);
        return chatRoomRepository.save(room);
    }

    // ================= CREATE GROUP =================
    @Override
    public ChatRoom createGroup(CreateRoomRequest request, String creatorId) {

        Set<String> members = new HashSet<>(request.getMemberIds());
        members.add(creatorId);

        ChatRoom room = ChatRoom.builder()
                .roomId(UUID.randomUUID().toString())
                .type(ChatRoomType.GROUP)
                .memberIds(members)
                .createdAt(LocalDateTime.now())
                .build();

        return chatRoomRepository.save(room);
    }

    // ================= SEND MESSAGE =================
    @Override
    public MessageResponse sendMessage(String senderId, SendMessageRequest request) {

        ChatRoom room = chatRoomRepository.findByRoomId(request.getRoomId());

        if (room == null) throw new RuntimeException("Room not found");

        if (!room.getMemberIds().contains(senderId)) {
            throw new RuntimeException("Not in room");
        }

        MessageType type = parseType(request.getType());

        Message message = Message.builder()
                .roomId(request.getRoomId())
                .senderId(senderId)
                .content(request.getContent())
                .type(type)
                .createdAt(LocalDateTime.now())
                .build();

        Message saved = messageRepository.save(message);

        // update room
        room.setLastMessageId(saved.getId());
        room.setLastMessageAt(saved.getCreatedAt());
        chatRoomRepository.save(room);

        // seen for sender
        messageStatusRepository.save(
                MessageStatus.builder()
                        .messageId(saved.getId())
                        .userId(senderId)
                        .isSeen(true)
                        .build()
        );

        MessageResponse res = toResponse(saved, senderId);

        // realtime
        messagingTemplate.convertAndSend(
                "/topic/room/" + request.getRoomId(),
                res
        );

        return res;
    }

    // ================= GET MESSAGES =================
    @Override
    public List<MessageResponse> getMessages(String roomId, int page, int size, String userId) {

        Pageable pageable = PageRequest.of(page, size);

        return messageRepository
                .findByRoomIdOrderByCreatedAtDesc(roomId, pageable)
                .stream()
                .map(msg -> toResponse(msg, userId))
                .toList();
    }

    // ================= ROOMS =================
    @Override
    public List<ChatRoomResponse> getRooms(String userId) {

        return chatRoomRepository.findByMemberIdsContaining(userId)
                .stream()
                .map(room -> {

                    Message last = room.getLastMessageId() != null
                            ? messageRepository.findById(room.getLastMessageId()).orElse(null)
                            : null;

                    return ChatRoomResponse.builder()
                            .roomId(room.getRoomId())
                            .memberIds(room.getMemberIds())
                            .lastMessage(last != null ? last.getContent() : null)
                            .lastMessageTime(room.getLastMessageAt())
                            .unreadCount(countUnread(room.getRoomId(), userId))
                            .build();
                }).toList();
    }

    // ================= SEEN =================
    @Override
    public void markAsSeen(String roomId, String userId) {

        List<Message> messages = messageRepository
                .findByRoomIdOrderByCreatedAtDesc(roomId, PageRequest.of(0, 50));

        for (Message msg : messages) {

            if (messageStatusRepository
                    .findByMessageIdAndUserId(msg.getId(), userId)
                    .isEmpty()) {

                messageStatusRepository.save(
                        MessageStatus.builder()
                                .messageId(msg.getId())
                                .userId(userId)
                                .isSeen(true)
                                .build()
                );
            }
        }
    }

    // ================= UNREAD =================
    private int countUnread(String roomId, String userId) {

        List<Message> messages = messageRepository
                .findByRoomIdOrderByCreatedAtDesc(roomId, PageRequest.of(0, 100));

        return (int) messages.stream()
                .filter(m -> !m.getSenderId().equals(userId))
                .filter(m -> messageStatusRepository
                        .findByMessageIdAndUserId(m.getId(), userId)
                        .isEmpty())
                .count();
    }

    // ================= MAPPER =================
    private MessageResponse toResponse(Message message, String currentUserId) {

        User user = userRepository.findById(message.getSenderId()).orElse(null);

        return MessageResponse.builder()
                .id(message.getId())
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
}