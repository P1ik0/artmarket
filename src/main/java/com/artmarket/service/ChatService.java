package com.artmarket.service;

import com.artmarket.dto.request.ChatMessageRequest;
import com.artmarket.dto.response.ChatMessageResponse;

import java.util.List;

public interface ChatService {
    List<ChatMessageResponse> getMessages(String email, Long orderId);
    ChatMessageResponse sendMessage(String email, Long orderId, ChatMessageRequest request);
}
