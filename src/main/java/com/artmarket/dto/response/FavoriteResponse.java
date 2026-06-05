package com.artmarket.dto.response;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Builder
public class FavoriteResponse {
    private Long id;
    private ArtistSummaryResponse artist;
    private LocalDateTime createdAt;
}
