package com.backend.chat.controller;

import com.backend.chat.dto.ChatRoomResponse;
import com.backend.chat.dto.CreateRoomRequest;
import com.backend.chat.dto.MessageResponse;
import com.backend.chat.dto.SendMessageRequest;
import com.backend.chat.entity.ChatRoom;
import com.backend.chat.service.ChatService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/chat")
@RequiredArgsConstructor
public class ChatController {

    private final ChatService chatService;

    // ===== PRIVATE CHAT =====
    @PostMapping("/private")
    public ChatRoom createPrivate(
            @RequestParam String userId,
            Authentication auth
    ) {
        return chatService.createPrivateRoom(auth.getName(), userId);
    }

    // ===== GROUP CHAT =====
    @PostMapping("/group")
    public ChatRoom createGroup(
            @RequestBody CreateRoomRequest request,
            Authentication auth
    ) {
        return chatService.createGroup(request, auth.getName());
    }

    // ===== SEND =====
    @PostMapping("/send")
    public MessageResponse send(
            @RequestBody SendMessageRequest request,
            Authentication auth
    ) {
        return chatService.sendMessage(auth.getName(), request);
    }

    // ===== GET MESSAGES =====
    @GetMapping("/{roomId}/messages")
    public List<MessageResponse> getMessages(
            @PathVariable String roomId,
            @RequestParam int page,
            @RequestParam int size,
            Authentication auth
    ) {
        return chatService.getMessages(roomId, page, size, auth.getName());
    }

    // ===== ROOMS =====
    @GetMapping("/rooms")
    public List<ChatRoomResponse> getRooms(Authentication auth) {
        return chatService.getRooms(auth.getName());
    }

    // ===== SEEN =====
    @PostMapping("/{roomId}/seen")
    public void seen(@PathVariable String roomId, Authentication auth) {
        chatService.markAsSeen(roomId, auth.getName());
    }
}
