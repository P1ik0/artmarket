package com.artmarket.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ArtistWishlistItemRequest {
    @NotBlank @Size(max = 200)
    private String title;
    private String description;
    private String exampleImageUrl;
}
