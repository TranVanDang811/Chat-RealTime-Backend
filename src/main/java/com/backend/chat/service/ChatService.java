package com.backend.chat.service;

import com.backend.chat.dto.ChatRoomResponse;
import com.backend.chat.dto.CreateRoomRequest;
import com.backend.chat.dto.MessageResponse;
import com.backend.chat.dto.SendMessageRequest;
import com.backend.chat.entity.ChatRoom;

import java.util.List;

public interface ChatService {

    ChatRoom createPrivateRoom(String userA, String userB);

    ChatRoom createGroup(CreateRoomRequest request, String creatorId);

    MessageResponse sendMessage(String senderId, SendMessageRequest request);

    List<MessageResponse> getMessages(String roomId, int page, int size, String userId);

    List<ChatRoomResponse> getRooms(String userId);

    void markAsSeen(String roomId, String userId);

}
