package com.artmarket.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class WipStageUploadRequest {
    @NotBlank @Size(max = 100)
    private String stageName;
    private String fileUrl;
    private String note;
}
