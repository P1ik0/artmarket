package com.artmarket.dto.response;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Builder
public class ArtistWishlistItemResponse {
    private Long id;
    private String title;
    private String description;
    private String exampleImageUrl;
    private LocalDateTime createdAt;
}
