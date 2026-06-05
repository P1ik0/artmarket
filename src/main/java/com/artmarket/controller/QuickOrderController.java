package com.artmarket.controller;

import com.artmarket.dto.request.QuickOrderRequestDto;
import com.artmarket.dto.response.QuickOrderResponse;
import com.artmarket.entity.QuickOrderStatus;
import com.artmarket.service.QuickOrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class QuickOrderController {

    private final QuickOrderService quickOrderService;

    @PostMapping("/quick-order")
    public ResponseEntity<QuickOrderResponse> create(@Valid @RequestBody QuickOrderRequestDto dto) {
        return ResponseEntity.ok(quickOrderService.create(dto));
    }

    @GetMapping("/artist/quick-orders")
    @PreAuthorize("hasRole('ARTIST')")
    public ResponseEntity<List<QuickOrderResponse>> getMyRequests(
            @AuthenticationPrincipal UserDetails user) {
        return ResponseEntity.ok(quickOrderService.getMyRequests(user.getUsername()));
    }

    @PutMapping("/artist/quick-orders/{id}/status")
    @PreAuthorize("hasRole('ARTIST')")
    public ResponseEntity<QuickOrderResponse> updateStatus(
            @PathVariable Long id,
            @RequestParam QuickOrderStatus status,
            @AuthenticationPrincipal UserDetails user) {
        return ResponseEntity.ok(quickOrderService.updateStatus(id, status, user.getUsername()));
    }
}
