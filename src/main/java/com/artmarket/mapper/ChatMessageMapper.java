package com.artmarket.mapper;

import com.artmarket.dto.response.ChatMessageResponse;
import com.artmarket.entity.ChatMessage;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ChatMessageMapper {

    public ChatMessageResponse toResponse(ChatMessage message) {
        return ChatMessageResponse.builder()
                .id(message.getId())
                .senderId(message.getSender().getId())
                .senderEmail(message.getSender().getEmail())
                .content(message.getContent())
                .imageUrl(message.getImageUrl())
                .sentAt(message.getSentAt())
                .isRead(message.isRead())
                .build();
    }

    public List<ChatMessageResponse> toResponseList(List<ChatMessage> messages) {
        return messages.stream().map(this::toResponse).toList();
    }
}
