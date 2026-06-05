package com.artmarket.service.impl;

import com.artmarket.dto.request.ArtistProfileRequest;
import com.artmarket.dto.response.ArtistProfileResponse;
import com.artmarket.dto.response.ArtistSummaryResponse;
import com.artmarket.dto.response.PagedResponse;
import com.artmarket.entity.ArtistProfile;
import com.artmarket.entity.User;
import com.artmarket.exception.AccessDeniedException;
import com.artmarket.exception.BusinessException;
import com.artmarket.exception.ResourceNotFoundException;
import com.artmarket.mapper.ArtistProfileMapper;
import com.artmarket.repository.ArtistProfileRepository;
import com.artmarket.repository.ReviewRepository;
import com.artmarket.repository.UserRepository;
import com.artmarket.service.ArtistProfileService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ArtistProfileServiceImpl implements ArtistProfileService {

    private final ArtistProfileRepository artistProfileRepository;
    private final UserRepository userRepository;
    private final ReviewRepository reviewRepository;
    private final ArtistProfileMapper artistProfileMapper;

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<ArtistSummaryResponse> findAll(String search, String category, Double minRating,
                                                         BigDecimal maxPrice, BigDecimal minPrice,
                                                         Boolean openOnly, String sortBy, int page, int size) {
        List<ArtistProfile> profiles = artistProfileRepository.findWithFilters(
                search   != null ? search   : "",
                category != null ? category : "",
                minRating, maxPrice, minPrice, openOnly);
        List<ArtistSummaryResponse> all = sort(artistProfileMapper.toSummaryList(profiles), sortBy);

        long total = all.size();
        int totalPages = (int) Math.ceil((double) total / size);
        int from = page * size;
        int to = (int) Math.min((long) from + size, total);
        List<ArtistSummaryResponse> content = from >= total ? List.of() : all.subList(from, to);

        return new PagedResponse<>(content, page, size, total, totalPages);
    }

    @Override
    @Transactional(readOnly = true)
    public ArtistProfileResponse findById(Long id) {
        ArtistProfile profile = artistProfileRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("ArtistProfile", id));
        return artistProfileMapper.toResponse(profile);
    }

    @Override
    @Transactional
    public ArtistProfileResponse updateProfile(String email, ArtistProfileRequest request) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        ArtistProfile profile = artistProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new AccessDeniedException("Artist profile not found for this user"));

        profile.setDisplayName(request.getDisplayName());
        profile.setBio(request.getBio());
        profile.setAvatarUrl(request.getAvatarUrl());
        profile.setBannerUrl(request.getBannerUrl());
        profile.setInstagramUrl(request.getInstagramUrl());
        profile.setTelegramUrl(request.getTelegramUrl());
        if (request.getTosText() != null) profile.setTosText(request.getTosText());
        if (request.getCommissionSlotsTotal() != null && request.getCommissionSlotsTotal() >= 1) {
            profile.setCommissionSlotsTotal(request.getCommissionSlotsTotal());
        }

        artistProfileRepository.save(profile);
        return artistProfileMapper.toResponse(profile);
    }

    @Override
    @Transactional
    public ArtistProfileResponse toggleCommissionStatus(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        ArtistProfile profile = artistProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new AccessDeniedException("Artist profile not found"));
        boolean tryingToOpen = !profile.isOpenForCommissions();
        if (tryingToOpen && profile.getCommissionSlotsUsed() >= profile.getCommissionSlotsTotal()) {
            throw new BusinessException("Cannot open for commissions: all slots are full ("
                    + profile.getCommissionSlotsUsed() + "/" + profile.getCommissionSlotsTotal() + ")");
        }
        profile.setOpenForCommissions(!profile.isOpenForCommissions());
        artistProfileRepository.save(profile);
        return artistProfileMapper.toResponse(profile);
    }

    @Override
    @Transactional
    public ArtistProfileResponse updateSlots(String email, int slotsTotal) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        ArtistProfile profile = artistProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new AccessDeniedException("Artist profile not found"));
        if (slotsTotal < 1 || slotsTotal > 20) {
            throw new BusinessException("Slots total must be between 1 and 20");
        }
        profile.setCommissionSlotsTotal(slotsTotal);
        if (profile.getCommissionSlotsUsed() >= slotsTotal) {
            profile.setOpenForCommissions(false);
        }
        artistProfileRepository.save(profile);
        return artistProfileMapper.toResponse(profile);
    }

    @Override
    @Transactional
    public ArtistProfileResponse updateTos(String email, String tosText) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        ArtistProfile profile = artistProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new AccessDeniedException("Artist profile not found"));
        profile.setTosText(tosText);
        artistProfileRepository.save(profile);
        return artistProfileMapper.toResponse(profile);
    }

    @Override
    @Transactional
    public void recalculateRating(Long artistProfileId) {
        Double avg = reviewRepository.calculateAverageRating(artistProfileId);
        ArtistProfile profile = artistProfileRepository.findById(artistProfileId)
                .orElseThrow(() -> ResourceNotFoundException.of("ArtistProfile", artistProfileId));
        profile.setAvgRating(avg != null ? avg : 0.0);
        artistProfileRepository.save(profile);
    }

    private List<ArtistSummaryResponse> sort(List<ArtistSummaryResponse> list, String sortBy) {
        if (sortBy == null) return list;
        return switch (sortBy) {
            case "rating" -> list.stream()
                    .sorted(Comparator.comparingDouble(ArtistSummaryResponse::getAvgRating).reversed())
                    .toList();
            case "price" -> list.stream()
                    .sorted(Comparator.comparing(a -> a.getMinPrice() != null ? a.getMinPrice() : BigDecimal.ZERO))
                    .toList();
            case "orders" -> list.stream()
                    .sorted(Comparator.comparingInt(ArtistSummaryResponse::getTotalOrders).reversed())
                    .toList();
            default -> list;
        };
    }
}
