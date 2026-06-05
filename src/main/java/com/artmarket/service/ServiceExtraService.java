package com.artmarket.service;

import com.artmarket.dto.request.ServiceExtraRequest;
import com.artmarket.dto.response.ServiceExtraResponse;
import java.util.List;

public interface ServiceExtraService {
    List<ServiceExtraResponse> getExtras(Long serviceId);
    List<ServiceExtraResponse> getActiveExtras(Long serviceId);
    ServiceExtraResponse add(String email, Long serviceId, ServiceExtraRequest request);
    ServiceExtraResponse update(String email, Long serviceId, Long extraId, ServiceExtraRequest request);
    void delete(String email, Long serviceId, Long extraId);
}
