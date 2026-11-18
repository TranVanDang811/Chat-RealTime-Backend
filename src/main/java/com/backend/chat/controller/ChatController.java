package com.backend.chat.controller;

import com.backend.chat.dto.*;
import com.backend.chat.entity.ChatRoom;
import com.backend.chat.entity.ChatSummary;
import com.backend.chat.repository.ChatRoomRepository;
import com.backend.chat.service.AISummaryService;
import com.backend.chat.service.ChatService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;
import java.util.Map;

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
            @Valid @RequestBody AddMembersRequest request,
            Authentication auth
    ) {
        return ApiResponse.<ChatRoomResponse>builder()
                .result(chatService.addMembersToRoom(roomId, request.getMemberIds(), auth.getName()))
                .build();
    }

    @PostMapping("/summarize/{roomId}")
    public ChatSummary summarize(@PathVariable String roomId,
                                 @RequestParam(defaultValue = "30") int limit,
                                 @RequestParam(defaultValue = "false") boolean forceRefresh) {
        return aiSummaryService.summarizeRoom(roomId, limit, forceRefresh);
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
            @Valid @RequestBody CreateRoomRequest request,
            Authentication auth
    ) {
        return ApiResponse.<ChatRoomResponse>builder()
                .result(chatService.createGroup(request, auth.getName()))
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
            @Valid @RequestBody UpdateRoomNameRequest request,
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

    // ===== UPDATE MEMBER NICKNAME =====
    @PutMapping("/room/nickname")
    public ApiResponse<ChatRoomResponse> updateNickname(
            @Valid @RequestBody UpdateNicknameRequest request,
            Principal principal
    ) {
        ChatRoomResponse response = chatService.updateNickname(
                request.getRoomId(),
                principal.getName(),
                request.getTargetUserId(),
                request.getNickname()
        );

        messagingTemplate.convertAndSend(
                "/topic/room/" + request.getRoomId(),
                response
        );

        return ApiResponse.<ChatRoomResponse>builder()
                .result(response)
                .message("Nickname updated successfully")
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

    // ===== RECALL MESSAGE =====
    @PutMapping("/messages/{messageId}/recall")
    public ApiResponse<MessageResponse> recallMessage(
            @PathVariable String messageId,
            Principal principal
    ) {
        MessageResponse response = chatService.recallMessage(messageId, principal.getName());
        return ApiResponse.<MessageResponse>builder()
                .result(response)
                .message("Thu hồi tin nhắn thành công")
                .build();
    }

    // ===== SEND MESSAGE (REST FALLBACK) =====
    @PostMapping("/send")
    public ApiResponse<MessageResponse> sendMessage(
            @Valid @RequestBody SendMessageRequest request,
            Authentication auth
    ) {
        MessageResponse response = chatService.sendMessage(auth.getName(), request);
        response.setTempId(request.getTempId());

        messagingTemplate.convertAndSend(
                "/topic/room/" + request.getRoomId(),
                response
        );

        ChatRoom room = chatRoomRepository.findByRoomId(request.getRoomId());
        if (room != null) {
            room.getMemberIds().stream()
                    .filter(memberId -> !memberId.equals(auth.getName()))
                    .forEach(memberId -> {
                        Map<String, Object> notification = Map.of("type", "NEW_MESSAGE", "data", response);
                        messagingTemplate.convertAndSendToUser(
                                memberId,
                                "/queue/notifications",
                                notification
                        );
                        messagingTemplate.convertAndSend(
                                "/topic/user/" + memberId + "/notifications",
                                notification
                        );
                    });
        }

        return ApiResponse.<MessageResponse>builder()
                .result(response)
                .build();
    }
}
