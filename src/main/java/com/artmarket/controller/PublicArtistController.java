package com.artmarket.controller;

import com.artmarket.dto.response.*;
import com.artmarket.service.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/artists")
@RequiredArgsConstructor
@Tag(name = "Artists Catalog", description = "Public artist catalog")
public class PublicArtistController {

    private final ArtistProfileService artistProfileService;
    private final PortfolioService portfolioService;
    private final ArtistListingService artistListingService;
    private final ReviewService reviewService;
    private final ArtistPaymentMethodService paymentMethodService;
    private final ArtistWishlistItemService wishlistService;
    private final ServiceExtraService serviceExtraService;
    private final WipStageService wipStageService;

    @GetMapping
    @Operation(summary = "List artists with optional filters, search and pagination")
    public ResponseEntity<PagedResponse<ArtistSummaryResponse>> listArtists(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) Double minRating,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false, defaultValue = "false") Boolean openOnly,
            @RequestParam(required = false, defaultValue = "rating") String sortBy,
            @RequestParam(required = false, defaultValue = "0") int page,
            @RequestParam(required = false, defaultValue = "12") int size) {
        return ResponseEntity.ok(artistProfileService.findAll(
                search, category, minRating, maxPrice, minPrice, openOnly, sortBy, page, size));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get artist profile")
    public ResponseEntity<ArtistProfileResponse> getArtist(@PathVariable Long id) {
        return ResponseEntity.ok(artistProfileService.findById(id));
    }

    @GetMapping("/{id}/portfolio")
    @Operation(summary = "Get artist portfolio")
    public ResponseEntity<List<PortfolioItemResponse>> getPortfolio(@PathVariable Long id) {
        return ResponseEntity.ok(portfolioService.findByArtist(id));
    }

    @GetMapping("/{id}/services")
    @Operation(summary = "Get artist services / price list with extras")
    public ResponseEntity<List<ArtistServiceResponse>> getServices(@PathVariable Long id) {
        return ResponseEntity.ok(artistListingService.findByArtist(id));
    }

    @GetMapping("/{id}/reviews")
    @Operation(summary = "Get reviews for an artist")
    public ResponseEntity<List<ReviewResponse>> getReviews(@PathVariable Long id) {
        return ResponseEntity.ok(reviewService.findByArtist(id));
    }

    @GetMapping("/{id}/payment-methods")
    @Operation(summary = "Get artist's payment methods (shown after order accepted)")
    public ResponseEntity<List<ArtistPaymentMethodResponse>> getPaymentMethods(@PathVariable Long id) {
        return ResponseEntity.ok(paymentMethodService.getByArtistProfileId(id));
    }

    @GetMapping("/{id}/wishlist")
    @Operation(summary = "Get artist's wishlist items")
    public ResponseEntity<List<ArtistWishlistItemResponse>> getWishlist(@PathVariable Long id) {
        return ResponseEntity.ok(wishlistService.getByArtist(id));
    }

    @GetMapping("/{artistId}/services/{serviceId}/extras")
    @Operation(summary = "Get active extras for a service (public)")
    public ResponseEntity<List<ServiceExtraResponse>> getServiceExtras(
            @PathVariable Long artistId,
            @PathVariable Long serviceId) {
        return ResponseEntity.ok(serviceExtraService.getActiveExtras(serviceId));
    }
}
