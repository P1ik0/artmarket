package com.artmarket.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class ServiceExtraRequest {
    @NotBlank @Size(max = 200)
    private String title;
    private String description;
    @DecimalMin("0.00")
    private BigDecimal price;
    private int sortOrder;
    private boolean isActive = true;
}
