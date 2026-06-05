package com.artmarket.service.impl;

import com.artmarket.dto.request.ArtistWishlistItemRequest;
import com.artmarket.dto.response.ArtistWishlistItemResponse;
import com.artmarket.entity.ArtistProfile;
import com.artmarket.entity.ArtistWishlistItem;
import com.artmarket.exception.AccessDeniedException;
import com.artmarket.exception.ResourceNotFoundException;
import com.artmarket.repository.ArtistProfileRepository;
import com.artmarket.repository.ArtistWishlistItemRepository;
import com.artmarket.repository.UserRepository;
import com.artmarket.service.ArtistWishlistItemService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ArtistWishlistItemServiceImpl implements ArtistWishlistItemService {

    private final ArtistWishlistItemRepository repo;
    private final ArtistProfileRepository artistProfileRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional(readOnly = true)
    public List<ArtistWishlistItemResponse> getByArtist(Long artistProfileId) {
        return repo.findByArtistProfileIdOrderByCreatedAtDesc(artistProfileId)
                .stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ArtistWishlistItemResponse> getMine(String email) {
        ArtistProfile profile = getProfile(email);
        return getByArtist(profile.getId());
    }

    @Override
    @Transactional
    public ArtistWishlistItemResponse add(String email, ArtistWishlistItemRequest request) {
        ArtistProfile profile = getProfile(email);
        ArtistWishlistItem item = ArtistWishlistItem.builder()
                .artistProfile(profile)
                .title(request.getTitle())
                .description(request.getDescription())
                .exampleImageUrl(request.getExampleImageUrl())
                .build();
        return toResponse(repo.save(item));
    }

    @Override
    @Transactional
    public ArtistWishlistItemResponse update(String email, Long id, ArtistWishlistItemRequest request) {
        ArtistProfile profile = getProfile(email);
        ArtistWishlistItem item = repo.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("WishlistItem", id));
        if (!item.getArtistProfile().getId().equals(profile.getId())) {
            throw new AccessDeniedException("Not your wishlist item");
        }
        item.setTitle(request.getTitle());
        item.setDescription(request.getDescription());
        item.setExampleImageUrl(request.getExampleImageUrl());
        return toResponse(repo.save(item));
    }

    @Override
    @Transactional
    public void delete(String email, Long id) {
        ArtistProfile profile = getProfile(email);
        ArtistWishlistItem item = repo.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("WishlistItem", id));
        if (!item.getArtistProfile().getId().equals(profile.getId())) {
            throw new AccessDeniedException("Not your wishlist item");
        }
        repo.delete(item);
    }

    private ArtistProfile getProfile(String email) {
        var user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return artistProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new AccessDeniedException("Artist profile not found"));
    }

    private ArtistWishlistItemResponse toResponse(ArtistWishlistItem i) {
        return ArtistWishlistItemResponse.builder()
                .id(i.getId())
                .title(i.getTitle())
                .description(i.getDescription())
                .exampleImageUrl(i.getExampleImageUrl())
                .createdAt(i.getCreatedAt())
                .build();
    }
}
