package com.artmarket.service.impl;

import com.artmarket.dto.response.ArtistSummaryResponse;
import com.artmarket.dto.response.FavoriteResponse;
import com.artmarket.entity.ArtistProfile;
import com.artmarket.entity.Favorite;
import com.artmarket.entity.User;
import com.artmarket.exception.BusinessException;
import com.artmarket.exception.ResourceNotFoundException;
import com.artmarket.mapper.ArtistProfileMapper;
import com.artmarket.repository.ArtistProfileRepository;
import com.artmarket.repository.FavoriteRepository;
import com.artmarket.repository.UserRepository;
import com.artmarket.service.FavoriteService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class FavoriteServiceImpl implements FavoriteService {

    private final FavoriteRepository favoriteRepository;
    private final UserRepository userRepository;
    private final ArtistProfileRepository artistProfileRepository;
    private final ArtistProfileMapper artistProfileMapper;

    @Override
    @Transactional
    public FavoriteResponse addFavorite(String userEmail, Long artistId) {
        User user = getUser(userEmail);
        ArtistProfile artist = artistProfileRepository.findById(artistId)
                .orElseThrow(() -> ResourceNotFoundException.of("ArtistProfile", artistId));

        if (favoriteRepository.existsByUserIdAndArtistId(user.getId(), artistId)) {
            throw new BusinessException("Artist is already in your favorites");
        }

        Favorite favorite = Favorite.builder()
                .user(user)
                .artist(artist)
                .build();
        favoriteRepository.save(favorite);
        return toResponse(favorite, artistProfileMapper.toSummary(artist));
    }

    @Override
    @Transactional
    public void removeFavorite(String userEmail, Long artistId) {
        User user = getUser(userEmail);
        if (!favoriteRepository.existsByUserIdAndArtistId(user.getId(), artistId)) {
            throw new ResourceNotFoundException("Favorite not found");
        }
        favoriteRepository.deleteByUserIdAndArtistId(user.getId(), artistId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<FavoriteResponse> getMyFavorites(String userEmail) {
        User user = getUser(userEmail);
        return favoriteRepository.findByUserIdOrderByCreatedAtDesc(user.getId())
                .stream()
                .map(f -> toResponse(f, artistProfileMapper.toSummary(f.getArtist())))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isFavorite(String userEmail, Long artistId) {
        User user = getUser(userEmail);
        return favoriteRepository.existsByUserIdAndArtistId(user.getId(), artistId);
    }

    private User getUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + email));
    }

    private FavoriteResponse toResponse(Favorite favorite, ArtistSummaryResponse artistSummary) {
        return FavoriteResponse.builder()
                .id(favorite.getId())
                .artist(artistSummary)
                .createdAt(favorite.getCreatedAt())
                .build();
    }
}
