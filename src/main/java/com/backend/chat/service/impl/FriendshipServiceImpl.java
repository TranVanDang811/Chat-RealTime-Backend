package com.backend.chat.service.impl;

import com.backend.chat.common.enums.FriendStatus;
import com.backend.chat.common.exception.AppException;
import com.backend.chat.common.exception.ErrorCode;
import com.backend.chat.common.mapper.UserMapper;
import com.backend.chat.dto.FriendRequestResponse;
import com.backend.chat.entity.Friendship;
import com.backend.chat.repository.FriendshipRepository;
import com.backend.chat.repository.UserRepository;
import com.backend.chat.service.ChatService;
import com.backend.chat.service.FriendshipService;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class FriendshipServiceImpl implements FriendshipService {

    private final FriendshipRepository friendshipRepository;
    private final ChatService chatService;
    private final SimpMessagingTemplate messagingTemplate;
    private final UserMapper userMapper;
    private final UserRepository userRepository;

    // ================= NOTIFY HELPER =================
    private void notifyUser(String userId, String type, Object payload) {
        Map<String, Object> message = Map.of("type", type, "data", payload);
        messagingTemplate.convertAndSendToUser(
                userId,
                "/queue/notifications",
                message
        );
        messagingTemplate.convertAndSend(
                "/topic/user/" + userId + "/notifications",
                message
        );
    }

    // ================= SEND REQUEST =================
    @Override
    public Friendship sendRequest(String receiverId) {

        String senderId = getCurrentUserId();

        if (senderId.equals(receiverId)) {
            throw new AppException(ErrorCode.CANNOT_ADD_YOURSELF);
        }

        Optional<Friendship> existing =
                friendshipRepository.findBySenderIdAndReceiverIdOrReceiverIdAndSenderId(
                        senderId, receiverId,
                        receiverId, senderId
                );

        if (existing.isPresent()) {

            Friendship f = existing.get();

            // người kia đã gửi cho mình trước → auto accept
            if (f.getReceiverId().equals(senderId)
                    && f.getStatus() == FriendStatus.PENDING) {

                f.setStatus(FriendStatus.ACCEPTED);
                f.setUpdatedAt(LocalDateTime.now());
                friendshipRepository.save(f);

                chatService.createPrivateRoom(f.getSenderId(), f.getReceiverId());

                notifyUser(f.getSenderId(),   "FRIEND_ACCEPTED", buildFriendResponse(f, f.getSenderId()));
                notifyUser(f.getReceiverId(), "FRIEND_ACCEPTED", buildFriendResponse(f, f.getReceiverId()));

                return f;
            }

            throw new AppException(ErrorCode.FRIEND_REQUEST_ALREADY_EXISTS);
        }

        Friendship friendship = Friendship.builder()
                .senderId(senderId)
                .receiverId(receiverId)
                .status(FriendStatus.PENDING)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        Friendship saved = friendshipRepository.save(friendship);

        var currentUser = userRepository.findById(senderId)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));

        notifyUser(receiverId, "FRIEND_REQUEST",
                FriendRequestResponse.builder()
                        .id(saved.getId())
                        .user(userMapper.toResponse(currentUser))
                        .build()
        );

        return saved;
    }

    // ================= ACCEPT =================
    @Override
    public Friendship acceptRequest(String id) {

        String currentUserId = getCurrentUserId();

        Friendship f = friendshipRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.NOT_FOUND));

        if (!f.getReceiverId().equals(currentUserId)) {
            throw new AppException(ErrorCode.NOT_ALLOWED);
        }

        f.setStatus(FriendStatus.ACCEPTED);
        f.setUpdatedAt(LocalDateTime.now());
        friendshipRepository.save(f);

        chatService.createPrivateRoom(f.getSenderId(), f.getReceiverId());

        notifyUser(f.getSenderId(),   "FRIEND_ACCEPTED", buildFriendResponse(f, f.getSenderId()));
        notifyUser(f.getReceiverId(), "FRIEND_ACCEPTED", buildFriendResponse(f, f.getReceiverId()));

        return f;
    }

    // ================= REJECT =================
    @Override
    public Friendship rejectRequest(String id) {

        String currentUserId = getCurrentUserId();

        Friendship f = friendshipRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.NOT_FOUND));

        if (!f.getReceiverId().equals(currentUserId)) {
            throw new AppException(ErrorCode.NOT_ALLOWED);
        }

        f.setStatus(FriendStatus.REJECTED);
        f.setUpdatedAt(LocalDateTime.now());
        friendshipRepository.save(f);

        notifyUser(f.getSenderId(), "FRIEND_REJECTED", f.getId());

        return f;
    }

    // ================= FRIEND LIST =================
    @Override
    public List<FriendRequestResponse> getFriends() {

        String userId = getCurrentUserId();

        return friendshipRepository
                .findFriends(userId, FriendStatus.ACCEPTED)
                .stream()
                .map(f -> buildFriendResponse(f, userId))
                .toList();
    }

    // ================= INCOMING =================
    @Override
    public List<FriendRequestResponse> getIncomingRequests() {

        String userId = getCurrentUserId();

        return friendshipRepository
                .findByReceiverIdAndStatus(userId, FriendStatus.PENDING)
                .stream()
                .map(f -> {
                    var sender = userRepository.findById(f.getSenderId()).orElseThrow();
                    return FriendRequestResponse.builder()
                            .id(f.getId())
                            .user(userMapper.toResponse(sender))
                            .build();
                })
                .toList();
    }

    // ================= OUTGOING =================
    @Override
    public List<FriendRequestResponse> getOutgoingRequests() {

        String userId = getCurrentUserId();

        return friendshipRepository
                .findBySenderIdAndStatus(userId, FriendStatus.PENDING)
                .stream()
                .map(f -> {
                    var receiver = userRepository.findById(f.getReceiverId()).orElseThrow();
                    return FriendRequestResponse.builder()
                            .id(f.getId())
                            .user(userMapper.toResponse(receiver))
                            .build();
                })
                .toList();
    }

    // ================= REMOVE =================
    @Override
    public void removeFriend(String id) {

        String currentUserId = getCurrentUserId();

        Friendship f = friendshipRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.NOT_FOUND));

        if (!f.getSenderId().equals(currentUserId)
                && !f.getReceiverId().equals(currentUserId)) {
            throw new AppException(ErrorCode.NOT_ALLOWED);
        }

        String otherId = f.getSenderId().equals(currentUserId)
                ? f.getReceiverId()
                : f.getSenderId();

        friendshipRepository.deleteById(id);

        notifyUser(otherId, "FRIEND_REMOVED", id);
    }

    // ================= HELPERS =================
    private String getCurrentUserId() {
        return SecurityContextHolder.getContext()
                .getAuthentication()
                .getName();
    }

    private FriendRequestResponse buildFriendResponse(Friendship f, String userId) {

        String otherId = f.getSenderId().equals(userId)
                ? f.getReceiverId()
                : f.getSenderId();

        var user = userRepository.findById(otherId).orElseThrow();

        return FriendRequestResponse.builder()
                .id(f.getId())
                .user(userMapper.toResponse(user))
                .build();
    }
}