package com.artmarket.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ArtistProfileRequest {

    @NotBlank
    @Size(max = 100)
    private String displayName;

    @Size(max = 2000)
    private String bio;

    @Size(max = 500)
    private String avatarUrl;

    @Size(max = 500)
    private String bannerUrl;

    @Size(max = 300)
    private String instagramUrl;

    @Size(max = 300)
    private String telegramUrl;

    private String tosText;

    private Integer commissionSlotsTotal;
}
