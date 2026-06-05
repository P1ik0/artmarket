package com.artmarket.service;

import com.artmarket.dto.request.ArtistServiceRequest;
import com.artmarket.dto.response.ArtistServiceResponse;

import java.util.List;

public interface ArtistListingService {
    List<ArtistServiceResponse> findByArtist(Long artistProfileId);
    ArtistServiceResponse addService(String email, ArtistServiceRequest request);
    ArtistServiceResponse updateService(String email, Long serviceId, ArtistServiceRequest request);
    void deleteService(String email, Long serviceId);
}
