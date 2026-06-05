package com.artmarket.service;

import com.artmarket.dto.request.WipStageFeedbackRequest;
import com.artmarket.dto.request.WipStageUploadRequest;
import com.artmarket.dto.response.WipStageResponse;
import java.util.List;

public interface WipStageService {
    List<WipStageResponse> getStages(String email, Long orderId);
    WipStageResponse upload(String artistEmail, Long orderId, WipStageUploadRequest request);
    WipStageResponse feedback(String clientEmail, Long orderId, Long wipId, WipStageFeedbackRequest request);
}
