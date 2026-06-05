package com.artmarket.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ResultFileRequest {

    @NotBlank
    private String resultFileUrl;
}
