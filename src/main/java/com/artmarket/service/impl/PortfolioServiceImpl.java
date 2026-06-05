package com.artmarket.service.impl;

import com.artmarket.dto.request.PortfolioItemRequest;
import com.artmarket.dto.response.PortfolioItemResponse;
import com.artmarket.entity.ArtistProfile;
import com.artmarket.entity.PortfolioItem;
import com.artmarket.entity.User;
import com.artmarket.exception.AccessDeniedException;
import com.artmarket.exception.ResourceNotFoundException;
import com.artmarket.mapper.PortfolioItemMapper;
import com.artmarket.repository.ArtistProfileRepository;
import com.artmarket.repository.PortfolioItemRepository;
import com.artmarket.repository.UserRepository;
import com.artmarket.service.PortfolioService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PortfolioServiceImpl implements PortfolioService {

    private final PortfolioItemRepository portfolioItemRepository;
    private final ArtistProfileRepository artistProfileRepository;
    private final UserRepository userRepository;
    private final PortfolioItemMapper portfolioItemMapper;

    @Override
    @Transactional(readOnly = true)
    public List<PortfolioItemResponse> findByArtist(Long artistProfileId) {
        return portfolioItemMapper.toResponseList(
                portfolioItemRepository.findByArtistProfileIdOrderByCreatedAtDesc(artistProfileId));
    }

    @Override
    @Transactional
    public PortfolioItemResponse addItem(String email, PortfolioItemRequest request) {
        ArtistProfile profile = getProfileByEmail(email);

        PortfolioItem item = PortfolioItem.builder()
                .artistProfile(profile)
                .title(request.getTitle())
                .description(request.getDescription())
                .imageUrl(request.getImageUrl())
                .category(request.getCategory())
                .build();

        portfolioItemRepository.save(item);
        return portfolioItemMapper.toResponse(item);
    }

    @Override
    @Transactional
    public void deleteItem(String email, Long itemId) {
        ArtistProfile profile = getProfileByEmail(email);

        PortfolioItem item = portfolioItemRepository.findById(itemId)
                .orElseThrow(() -> ResourceNotFoundException.of("PortfolioItem", itemId));

        if (!item.getArtistProfile().getId().equals(profile.getId())) {
            throw new AccessDeniedException("You can only delete your own portfolio items");
        }

        portfolioItemRepository.delete(item);
    }

    private ArtistProfile getProfileByEmail(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return artistProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new AccessDeniedException("Artist profile not found"));
    }
}
