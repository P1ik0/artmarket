package com.artmarket.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ArtistPaymentMethodRequest {
    @NotBlank @Size(max = 100)
    private String label;
    @NotBlank @Size(max = 500)
    private String details;
    private int sortOrder;
}
