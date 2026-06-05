package com.artmarket.controller;

import com.artmarket.dto.request.*;
import com.artmarket.dto.response.*;
import com.artmarket.service.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/artist")
@PreAuthorize("hasRole('ARTIST')")
@RequiredArgsConstructor
@Tag(name = "Artist Dashboard", description = "Artist profile and order management")
public class ArtistManagementController {

    private final ArtistProfileService artistProfileService;
    private final PortfolioService portfolioService;
    private final ArtistListingService artistListingService;
    private final OrderService orderService;
    private final ArtistPaymentMethodService paymentMethodService;
    private final ServiceExtraService serviceExtraService;
    private final WipStageService wipStageService;
    private final ArtistWishlistItemService wishlistService;
    private final FileUploadService fileUploadService;

    // --- Profile ---
    @PutMapping("/profile")
    @Operation(summary = "Update own artist profile")
    public ResponseEntity<ArtistProfileResponse> updateProfile(
            @AuthenticationPrincipal UserDetails user,
            @Valid @RequestBody ArtistProfileRequest request) {
        return ResponseEntity.ok(artistProfileService.updateProfile(user.getUsername(), request));
    }

    @PutMapping("/profile/commission-status")
    @Operation(summary = "Toggle open/closed for commissions")
    public ResponseEntity<ArtistProfileResponse> toggleCommissionStatus(
            @AuthenticationPrincipal UserDetails user) {
        return ResponseEntity.ok(artistProfileService.toggleCommissionStatus(user.getUsername()));
    }

    @PutMapping("/profile/slots")
    @Operation(summary = "Update commission slots limit (1-20)")
    public ResponseEntity<ArtistProfileResponse> updateSlots(
            @AuthenticationPrincipal UserDetails user,
            @Valid @RequestBody SlotUpdateRequest request) {
        return ResponseEntity.ok(artistProfileService.updateSlots(user.getUsername(), request.getSlotsTotal()));
    }

    @PutMapping("/profile/tos")
    @Operation(summary = "Set or update artist Terms of Service text")
    public ResponseEntity<ArtistProfileResponse> updateTos(
            @AuthenticationPrincipal UserDetails user,
            @RequestBody TosUpdateRequest request) {
        return ResponseEntity.ok(artistProfileService.updateTos(user.getUsername(), request.getTosText()));
    }

    // --- Payment Methods ---
    @GetMapping("/payment-methods")
    @Operation(summary = "Get my payment methods")
    public ResponseEntity<List<ArtistPaymentMethodResponse>> getPaymentMethods(
            @AuthenticationPrincipal UserDetails user) {
        return ResponseEntity.ok(paymentMethodService.getMyMethods(user.getUsername()));
    }

    @PostMapping("/payment-methods")
    @Operation(summary = "Add a payment method")
    public ResponseEntity<ArtistPaymentMethodResponse> addPaymentMethod(
            @AuthenticationPrincipal UserDetails user,
            @Valid @RequestBody ArtistPaymentMethodRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(paymentMethodService.add(user.getUsername(), request));
    }

    @PutMapping("/payment-methods/{id}")
    @Operation(summary = "Update a payment method")
    public ResponseEntity<ArtistPaymentMethodResponse> updatePaymentMethod(
            @AuthenticationPrincipal UserDetails user,
            @PathVariable Long id,
            @Valid @RequestBody ArtistPaymentMethodRequest request) {
        return ResponseEntity.ok(paymentMethodService.update(user.getUsername(), id, request));
    }

    @DeleteMapping("/payment-methods/{id}")
    @Operation(summary = "Delete a payment method")
    public ResponseEntity<Void> deletePaymentMethod(
            @AuthenticationPrincipal UserDetails user,
            @PathVariable Long id) {
        paymentMethodService.delete(user.getUsername(), id);
        return ResponseEntity.noContent().build();
    }

    // --- Portfolio ---
    @PostMapping("/portfolio")
    @Operation(summary = "Add portfolio item")
    public ResponseEntity<PortfolioItemResponse> addPortfolio(
            @AuthenticationPrincipal UserDetails user,
            @Valid @RequestBody PortfolioItemRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(portfolioService.addItem(user.getUsername(), request));
    }

    @DeleteMapping("/portfolio/{id}")
    @Operation(summary = "Delete portfolio item")
    public ResponseEntity<Void> deletePortfolio(
            @AuthenticationPrincipal UserDetails user,
            @PathVariable Long id) {
        portfolioService.deleteItem(user.getUsername(), id);
        return ResponseEntity.noContent().build();
    }

    // --- Services ---
    @PostMapping("/services")
    @Operation(summary = "Add service to price list")
    public ResponseEntity<ArtistServiceResponse> addService(
            @AuthenticationPrincipal UserDetails user,
            @Valid @RequestBody ArtistServiceRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(artistListingService.addService(user.getUsername(), request));
    }

    @PutMapping("/services/{id}")
    @Operation(summary = "Update a service")
    public ResponseEntity<ArtistServiceResponse> updateService(
            @AuthenticationPrincipal UserDetails user,
            @PathVariable Long id,
            @Valid @RequestBody ArtistServiceRequest request) {
        return ResponseEntity.ok(artistListingService.updateService(user.getUsername(), id, request));
    }

    @DeleteMapping("/services/{id}")
    @Operation(summary = "Deactivate a service")
    public ResponseEntity<Void> deleteService(
            @AuthenticationPrincipal UserDetails user,
            @PathVariable Long id) {
        artistListingService.deleteService(user.getUsername(), id);
        return ResponseEntity.noContent().build();
    }

    // --- Service Extras ---
    @GetMapping("/services/{serviceId}/extras")
    @Operation(summary = "List all extras for a service (including inactive)")
    public ResponseEntity<List<ServiceExtraResponse>> getExtras(
            @PathVariable Long serviceId) {
        return ResponseEntity.ok(serviceExtraService.getExtras(serviceId));
    }

    @PostMapping("/services/{serviceId}/extras")
    @Operation(summary = "Add extra/add-on to a service")
    public ResponseEntity<ServiceExtraResponse> addExtra(
            @AuthenticationPrincipal UserDetails user,
            @PathVariable Long serviceId,
            @Valid @RequestBody ServiceExtraRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(serviceExtraService.add(user.getUsername(), serviceId, request));
    }

    @PutMapping("/services/{serviceId}/extras/{extraId}")
    @Operation(summary = "Update a service extra")
    public ResponseEntity<ServiceExtraResponse> updateExtra(
            @AuthenticationPrincipal UserDetails user,
            @PathVariable Long serviceId,
            @PathVariable Long extraId,
            @Valid @RequestBody ServiceExtraRequest request) {
        return ResponseEntity.ok(serviceExtraService.update(user.getUsername(), serviceId, extraId, request));
    }

    @DeleteMapping("/services/{serviceId}/extras/{extraId}")
    @Operation(summary = "Delete a service extra")
    public ResponseEntity<Void> deleteExtra(
            @AuthenticationPrincipal UserDetails user,
            @PathVariable Long serviceId,
            @PathVariable Long extraId) {
        serviceExtraService.delete(user.getUsername(), serviceId, extraId);
        return ResponseEntity.noContent().build();
    }

    // --- Orders ---
    @GetMapping("/orders")
    @Operation(summary = "Get incoming orders")
    public ResponseEntity<List<OrderResponse>> getOrders(@AuthenticationPrincipal UserDetails user) {
        return ResponseEntity.ok(orderService.getArtistOrders(user.getUsername()));
    }

    @PutMapping("/orders/{id}/accept")
    @Operation(summary = "Accept an order")
    public ResponseEntity<OrderResponse> accept(
            @AuthenticationPrincipal UserDetails user,
            @PathVariable Long id) {
        return ResponseEntity.ok(orderService.acceptOrder(user.getUsername(), id));
    }

    @PutMapping("/orders/{id}/decline")
    @Operation(summary = "Decline an order")
    public ResponseEntity<OrderResponse> decline(
            @AuthenticationPrincipal UserDetails user,
            @PathVariable Long id) {
        return ResponseEntity.ok(orderService.declineOrder(user.getUsername(), id));
    }

    @PutMapping("/orders/{id}/status")
    @Operation(summary = "Change order status (IN_PROGRESS, WAITING_REVIEW)")
    public ResponseEntity<OrderResponse> changeStatus(
            @AuthenticationPrincipal UserDetails user,
            @PathVariable Long id,
            @Valid @RequestBody OrderStatusRequest request) {
        return ResponseEntity.ok(orderService.changeStatus(user.getUsername(), id, request));
    }

    @PutMapping("/orders/{id}/result")
    @Operation(summary = "Upload result file URL")
    public ResponseEntity<OrderResponse> uploadResult(
            @AuthenticationPrincipal UserDetails user,
            @PathVariable Long id,
            @Valid @RequestBody ResultFileRequest request) {
        return ResponseEntity.ok(orderService.uploadResult(user.getUsername(), id, request));
    }

    // --- WIP Stages ---
    @PostMapping("/orders/{orderId}/wip")
    @Operation(summary = "Upload a WIP stage (stageName, fileUrl, note)")
    public ResponseEntity<WipStageResponse> uploadWip(
            @AuthenticationPrincipal UserDetails user,
            @PathVariable Long orderId,
            @Valid @RequestBody WipStageUploadRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(wipStageService.upload(user.getUsername(), orderId, request));
    }

    @GetMapping("/orders/{orderId}/wip")
    @Operation(summary = "Get WIP stages for an order")
    public ResponseEntity<List<WipStageResponse>> getWip(
            @AuthenticationPrincipal UserDetails user,
            @PathVariable Long orderId) {
        return ResponseEntity.ok(wipStageService.getStages(user.getUsername(), orderId));
    }

    // --- Wishlist ---
    @GetMapping("/wishlist")
    @Operation(summary = "Get my wishlist items")
    public ResponseEntity<List<ArtistWishlistItemResponse>> getWishlist(
            @AuthenticationPrincipal UserDetails user) {
        return ResponseEntity.ok(wishlistService.getMine(user.getUsername()));
    }

    @PostMapping("/wishlist")
    @Operation(summary = "Add wishlist item")
    public ResponseEntity<ArtistWishlistItemResponse> addWishlist(
            @AuthenticationPrincipal UserDetails user,
            @Valid @RequestBody ArtistWishlistItemRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(wishlistService.add(user.getUsername(), request));
    }

    @PutMapping("/wishlist/{id}")
    @Operation(summary = "Update wishlist item")
    public ResponseEntity<ArtistWishlistItemResponse> updateWishlist(
            @AuthenticationPrincipal UserDetails user,
            @PathVariable Long id,
            @Valid @RequestBody ArtistWishlistItemRequest request) {
        return ResponseEntity.ok(wishlistService.update(user.getUsername(), id, request));
    }

    @DeleteMapping("/wishlist/{id}")
    @Operation(summary = "Delete wishlist item")
    public ResponseEntity<Void> deleteWishlist(
            @AuthenticationPrincipal UserDetails user,
            @PathVariable Long id) {
        wishlistService.delete(user.getUsername(), id);
        return ResponseEntity.noContent().build();
    }
}
