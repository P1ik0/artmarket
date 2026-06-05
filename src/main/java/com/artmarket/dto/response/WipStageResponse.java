package com.artmarket.dto.response;

import com.artmarket.entity.WipStageStatus;
import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Builder
public class WipStageResponse {
    private Long id;
    private Long orderId;
    private String stageName;
    private String fileUrl;
    private WipStageStatus status;
    private String note;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
