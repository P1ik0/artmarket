package com.artmarket.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class WipStageFeedbackRequest {
    @NotNull
    private com.artmarket.entity.WipStageStatus status;
    private String note;
}
