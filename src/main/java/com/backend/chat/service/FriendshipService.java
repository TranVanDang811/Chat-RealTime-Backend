package com.backend.chat.service;

import com.backend.chat.dto.FriendRequestResponse;
import com.backend.chat.dto.FriendResponse;
import com.backend.chat.entity.Friendship;

import java.util.List;

public interface FriendshipService {

    Friendship sendRequest(String receiverId);

    Friendship acceptRequest(String id);

    Friendship rejectRequest(String id);

    List<FriendRequestResponse> getFriends();

    List<FriendRequestResponse> getIncomingRequests();

    List<FriendRequestResponse> getOutgoingRequests();

    void removeFriend(String id);
}