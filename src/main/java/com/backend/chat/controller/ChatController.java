package com.backend.chat.controller;

import com.backend.chat.dto.*;
import com.backend.chat.entity.ChatRoom;
import com.backend.chat.entity.ChatSummary;
import com.backend.chat.repository.ChatRoomRepository;
import com.backend.chat.service.AISummaryService;
import com.backend.chat.service.ChatService;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/chat")
@RequiredArgsConstructor
public class ChatController {
    private final SimpMessagingTemplate messagingTemplate;
    private final ChatService chatService;
    private final ChatRoomRepository chatRoomRepository;
    private final AISummaryService aiSummaryService;

    @PostMapping("/rooms/{roomId}/members")
    public ApiResponse<ChatRoomResponse> addMembers(
            @PathVariable String roomId,
            @RequestBody AddMembersRequest request,
            Authentication auth
    ) {
        return ApiResponse.<ChatRoomResponse>builder()
                .result(chatService.addMembersToRoom(roomId, request.getMemberIds(), auth.getName()))
                .build();
    }

    @PostMapping("/summarize/{roomId}")
    public ChatSummary summarize(@PathVariable String roomId,
                                 @RequestParam(defaultValue = "30") int limit) {
        return aiSummaryService.summarizeRoom(roomId, limit);
    }

    // ===== PRIVATE CHAT =====
    @PostMapping("/private")
    public ApiResponse<ChatRoomResponse> createPrivate(
            @RequestParam String userId,
            Authentication auth
    ) {
        return ApiResponse.<ChatRoomResponse>builder()
                .result(chatService.createPrivateRoom(auth.getName(), userId))
                .build();
    }

    // ===== GROUP CHAT =====
    @PostMapping("/group")
    public ApiResponse<ChatRoomResponse> createGroup(
            @RequestBody CreateRoomRequest request,
            Authentication auth
    ) {
        return ApiResponse.<ChatRoomResponse>builder()
                .result(chatService.createGroup(request, auth.getName()))
                .build();
    }

    // ===== SEND MESSAGE =====
// ===== SEND MESSAGE =====
    @PostMapping("/send")
    public ApiResponse<MessageResponse> send(
            @RequestBody SendMessageRequest request,
            Authentication auth
    ) {
        MessageResponse res = chatService.sendMessage(auth.getName(), request);

        // Broadcast cho room (người đang xem room nhận message)
        messagingTemplate.convertAndSend(
                "/topic/room/" + request.getRoomId(),
                res
        );

        // ✅ Broadcast notification cho từng member KHÁC trong room
        ChatRoom room = chatRoomRepository.findByRoomId(request.getRoomId());
        if (room != null) {
            room.getMemberIds().stream()
                    .filter(memberId -> !memberId.equals(auth.getName()))
                    .forEach(memberId -> {
                        messagingTemplate.convertAndSend(
                                "/topic/user/" + memberId + "/notifications",
                                res
                        );
                    });
        }

        return ApiResponse.<MessageResponse>builder()
                .result(res)
                .build();
    }
    // ===== GET MESSAGES =====
    @GetMapping("/{roomId}/messages")
    public ApiResponse<List<MessageResponse>> getMessages(
            @PathVariable String roomId,
            @RequestParam int page,
            @RequestParam int size,
            Authentication auth
    ) {
        return ApiResponse.<List<MessageResponse>>builder()
                .result(chatService.getMessages(roomId, page, size, auth.getName()))
                .build();
    }

    // ===== GET ROOMS =====
    @GetMapping("/rooms")
    public ApiResponse<List<ChatRoomResponse>> getRooms(Authentication auth) {
        return ApiResponse.<List<ChatRoomResponse>>builder()
                .result(chatService.getRooms(auth.getName()))
                .build();
    }

    // ===== UPDATE ROOM NAME =====
    @PutMapping("/room/name")
    public ApiResponse<ChatRoomResponse> updateRoomName(
            @RequestBody UpdateRoomNameRequest request,
            Principal principal
    ) {
        ChatRoomResponse response = chatService.updateRoomName(
                request.getRoomId(),
                principal.getName(),
                request.getRoomName()
        );

        messagingTemplate.convertAndSend(
                "/topic/room/" + request.getRoomId(),
                response
        );

        return ApiResponse.<ChatRoomResponse>builder()
                .result(response)
                .message("RoomName updated successfully")
                .build();
    }

    // ===== SEEN =====
    @PostMapping("/{roomId}/seen")
    public ApiResponse<Void> seen(
            @PathVariable String roomId,
            Authentication auth
    ) {
        chatService.markAsSeen(roomId, auth.getName());

        return ApiResponse.<Void>builder().build();
    }
}
