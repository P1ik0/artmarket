package com.artmarket.service;

import com.artmarket.dto.request.ArtistWishlistItemRequest;
import com.artmarket.dto.response.ArtistWishlistItemResponse;
import java.util.List;

public interface ArtistWishlistItemService {
    List<ArtistWishlistItemResponse> getByArtist(Long artistProfileId);
    List<ArtistWishlistItemResponse> getMine(String email);
    ArtistWishlistItemResponse add(String email, ArtistWishlistItemRequest request);
    ArtistWishlistItemResponse update(String email, Long id, ArtistWishlistItemRequest request);
    void delete(String email, Long id);
}
