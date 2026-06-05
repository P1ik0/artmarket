package com.artmarket.dto.response;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Builder
public class ChatMessageResponse {
    private Long id;
    private Long senderId;
    private String senderEmail;
    private String content;
    private String imageUrl;
    private LocalDateTime sentAt;
    private boolean isRead;
}
