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
    public ApiResponse<Friendship> sendRequest(@PathVariable String receiverId) {
        return ApiResponse.<Friendship>builder()
                .result(friendshipService.sendRequest(receiverId))
                .build();
    }

    @PutMapping("/accept/{id}")
    public ApiResponse<Friendship> accept(@PathVariable String id) {
        return ApiResponse.<Friendship>builder()
                .result(friendshipService.acceptRequest(id))
                .build();
    }

    @PutMapping("/reject/{id}")
    public ApiResponse<Friendship> reject(@PathVariable String id) {
        return ApiResponse.<Friendship>builder()
                .result(friendshipService.rejectRequest(id))
                .build();
    }

    @GetMapping
    public ApiResponse<List<FriendRequestResponse>> getFriends() {
        return ApiResponse.<List<FriendRequestResponse>>builder()
                .result(friendshipService.getFriends())
                .build();
    }

    @GetMapping("/incoming")
    public ApiResponse<List<FriendRequestResponse>> incoming() {
        return ApiResponse.<List<FriendRequestResponse>>builder()
                .result(friendshipService.getIncomingRequests())
                .build();
    }

    @GetMapping("/outgoing")
    public ApiResponse<List<FriendRequestResponse>> outgoing() {
        return ApiResponse.<List<FriendRequestResponse>>builder()
                .result(friendshipService.getOutgoingRequests())
                .build();
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> remove(@PathVariable String id) {
        friendshipService.removeFriend(id);
        return ApiResponse.<Void>builder().build();
    }
}