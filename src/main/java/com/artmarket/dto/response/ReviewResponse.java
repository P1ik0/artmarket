package com.artmarket.dto.response;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Builder
public class ReviewResponse {
    private Long id;
    private Long orderId;
    private Long clientId;
    private String clientEmail;
    private Integer rating;
    private String comment;
    private LocalDateTime createdAt;
}
