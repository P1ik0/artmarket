package com.artmarket.service;

import com.artmarket.dto.response.FavoriteResponse;

import java.util.List;

public interface FavoriteService {
    FavoriteResponse addFavorite(String userEmail, Long artistId);
    void removeFavorite(String userEmail, Long artistId);
    List<FavoriteResponse> getMyFavorites(String userEmail);
    boolean isFavorite(String userEmail, Long artistId);
}
