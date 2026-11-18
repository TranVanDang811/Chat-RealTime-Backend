package com.backend.chat.service;

import com.backend.chat.dto.ChatRoomResponse;
import com.backend.chat.dto.CreateRoomRequest;
import com.backend.chat.dto.MessageResponse;
import com.backend.chat.dto.SendMessageRequest;

import java.util.List;

public interface ChatService {

    ChatRoomResponse createPrivateRoom(String userA, String userB);

    ChatRoomResponse createGroup(CreateRoomRequest request, String creatorId);

    MessageResponse sendMessage(String senderId, SendMessageRequest request);

    List<MessageResponse> getMessages(String roomId, int page, int size, String userId);

    List<ChatRoomResponse> getRooms(String userId);

    void markAsSeen(String roomId, String userId);

    ChatRoomResponse updateRoomName(String roomId, String userId, String newName);

    ChatRoomResponse addMembersToRoom(String roomId, List<String> memberIds, String requesterId);

    ChatRoomResponse updateNickname(String roomId, String requesterId, String targetUserId, String nickname);

    MessageResponse recallMessage(String messageId, String userId);
}
