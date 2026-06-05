package com.artmarket.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.util.List;

@Data
public class OrderRequest {

    @NotNull
    private Long serviceId;

    @NotBlank
    private String description;

    private List<Long> selectedExtraIds;

    private boolean tosAccepted;
}
