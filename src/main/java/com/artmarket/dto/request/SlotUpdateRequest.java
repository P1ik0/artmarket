package com.artmarket.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class SlotUpdateRequest {

    @NotNull
    @Min(1)
    @Max(20)
    private Integer slotsTotal;
}
