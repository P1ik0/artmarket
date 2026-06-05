package com.artmarket.dto.request;

import lombok.Data;

@Data
public class ChatMessageRequest {
    private String content;
    private String imageUrl;
}
