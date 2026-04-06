package com.backend.chat.controller;

import com.backend.chat.dto.ApiResponse;
import com.backend.chat.dto.FriendRequestResponse;
import com.backend.chat.dto.FriendResponse;
import com.backend.chat.entity.Friendship;
import com.backend.chat.service.FriendshipService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/friends")
@RequiredArgsConstructor
public class FriendshipController {

    private final FriendshipService friendshipService;

    @PostMapping("/request/{receiverId}")
    public Friendship sendRequest(@PathVariable String receiverId) {
        return friendshipService.sendRequest(receiverId);
    }

    @PutMapping("/accept/{id}")
    public Friendship accept(@PathVariable String id) {
        return friendshipService.acceptRequest(id);
    }

    @PutMapping("/reject/{id}")
    public Friendship reject(@PathVariable String id) {
        return friendshipService.rejectRequest(id);
    }

    @GetMapping
    public List<FriendRequestResponse> getFriends() {
        return friendshipService.getFriends();
    }

    @GetMapping("/incoming")
    public List<FriendRequestResponse> incoming() {
        return friendshipService.getIncomingRequests();
    }

    @GetMapping("/outgoing")
    public List<FriendRequestResponse> outgoing() {
        return friendshipService.getOutgoingRequests();
    }

    @DeleteMapping("/{id}")
    public void remove(@PathVariable String id) {
        friendshipService.removeFriend(id);
    }
}