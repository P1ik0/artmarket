package com.artmarket.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class ArtistServiceRequest {

    @NotBlank
    @Size(max = 200)
    private String title;

    @Size(max = 2000)
    private String description;

    @NotNull
    @DecimalMin("0.01")
    private BigDecimal price;

    @Size(max = 10)
    private String currency = "USD";

    @Min(1)
    @Max(365)
    private Integer deliveryDays;

    private boolean deadlineFlexible = false;

    private Boolean isActive = true;
}
