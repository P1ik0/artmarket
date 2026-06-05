package com.artmarket.service;

import com.artmarket.dto.request.ArtistPaymentMethodRequest;
import com.artmarket.dto.response.ArtistPaymentMethodResponse;
import java.util.List;

public interface ArtistPaymentMethodService {
    List<ArtistPaymentMethodResponse> getMyMethods(String email);
    List<ArtistPaymentMethodResponse> getByArtistProfileId(Long artistProfileId);
    ArtistPaymentMethodResponse add(String email, ArtistPaymentMethodRequest request);
    ArtistPaymentMethodResponse update(String email, Long id, ArtistPaymentMethodRequest request);
    void delete(String email, Long id);
}
