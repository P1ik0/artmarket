package com.artmarket.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class QuickOrderRequestDto {

    @NotNull
    @Positive
    private Long artistId;

    private Long serviceId;

    @NotBlank
    @Email
    private String clientEmail;

    @NotBlank
    @Size(max = 100)
    private String clientName;

    @NotBlank
    @Size(max = 2000)
    private String description;

    @DecimalMin("0")
    private BigDecimal budget;
}
