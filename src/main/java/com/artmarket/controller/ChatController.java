package com.artmarket.controller;

import com.artmarket.dto.request.ChatMessageRequest;
import com.artmarket.dto.response.ChatMessageResponse;
import com.artmarket.service.ChatService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders/{orderId}/messages")
@RequiredArgsConstructor
@Tag(name = "Chat", description = "Order chat between artist and client")
public class ChatController {

    private final ChatService chatService;

    @GetMapping
    @Operation(summary = "Get chat history for an order")
    public ResponseEntity<List<ChatMessageResponse>> getMessages(
            @AuthenticationPrincipal UserDetails user,
            @PathVariable Long orderId) {
        return ResponseEntity.ok(chatService.getMessages(user.getUsername(), orderId));
    }

    @PostMapping
    @Operation(summary = "Send a message in the order chat")
    public ResponseEntity<ChatMessageResponse> sendMessage(
            @AuthenticationPrincipal UserDetails user,
            @PathVariable Long orderId,
            @Valid @RequestBody ChatMessageRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(chatService.sendMessage(user.getUsername(), orderId, request));
    }
}
