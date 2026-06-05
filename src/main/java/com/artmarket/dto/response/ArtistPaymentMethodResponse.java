package com.artmarket.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ArtistPaymentMethodResponse {
    private Long id;
    private String label;
    private String details;
    private int sortOrder;
}
