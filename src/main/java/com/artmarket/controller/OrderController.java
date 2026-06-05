package com.artmarket.controller;

import com.artmarket.dto.request.OrderRequest;
import com.artmarket.dto.request.ReviewRequest;
import com.artmarket.dto.request.WipStageFeedbackRequest;
import com.artmarket.dto.response.OrderResponse;
import com.artmarket.dto.response.ReviewResponse;
import com.artmarket.dto.response.WipStageResponse;
import com.artmarket.entity.OrderStatus;
import com.artmarket.exception.BusinessException;
import com.artmarket.exception.ResourceNotFoundException;
import com.artmarket.service.OrderService;
import com.artmarket.service.ReviewService;
import com.artmarket.service.WipStageService;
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
@RequestMapping("/api/orders")
@RequiredArgsConstructor
@Tag(name = "Client Orders", description = "Order management for clients")
public class OrderController {

    private final OrderService orderService;
    private final ReviewService reviewService;
    private final WipStageService wipStageService;

    @PostMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Create a new order")
    public ResponseEntity<OrderResponse> createOrder(
            @AuthenticationPrincipal UserDetails user,
            @Valid @RequestBody OrderRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(orderService.createOrder(user.getUsername(), request));
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get all my orders (as client)")
    public ResponseEntity<List<OrderResponse>> getMyOrders(@AuthenticationPrincipal UserDetails user) {
        return ResponseEntity.ok(orderService.getClientOrders(user.getUsername()));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get order details")
    public ResponseEntity<OrderResponse> getOrder(
            @AuthenticationPrincipal UserDetails user,
            @PathVariable Long id) {
        return ResponseEntity.ok(orderService.getOrderById(user.getUsername(), id));
    }

    @PutMapping("/{id}/approve")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Client approves the delivery (WAITING_REVIEW → COMPLETED)")
    public ResponseEntity<OrderResponse> approve(
            @AuthenticationPrincipal UserDetails user,
            @PathVariable Long id) {
        return ResponseEntity.ok(orderService.approveOrder(user.getUsername(), id));
    }

    @PutMapping("/{id}/revision")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Client requests a revision (WAITING_REVIEW → IN_PROGRESS)")
    public ResponseEntity<OrderResponse> revision(
            @AuthenticationPrincipal UserDetails user,
            @PathVariable Long id) {
        return ResponseEntity.ok(orderService.requestRevision(user.getUsername(), id));
    }

    @PutMapping("/{id}/cancel")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Cancel an order (only if PENDING)")
    public ResponseEntity<OrderResponse> cancel(
            @AuthenticationPrincipal UserDetails user,
            @PathVariable Long id) {
        return ResponseEntity.ok(orderService.cancelOrder(user.getUsername(), id));
    }

    @GetMapping("/{id}/download")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get result file URL (only if COMPLETED)")
    public ResponseEntity<String> download(
            @AuthenticationPrincipal UserDetails user,
            @PathVariable Long id) {
        OrderResponse order = orderService.getOrderById(user.getUsername(), id);
        if (order.getStatus() != OrderStatus.COMPLETED) {
            throw new BusinessException("Result is only available for COMPLETED orders");
        }
        if (order.getResultFileUrl() == null) {
            throw new ResourceNotFoundException("Result file not uploaded yet");
        }
        return ResponseEntity.ok(order.getResultFileUrl());
    }

    @GetMapping("/{id}/wip")
    @Operation(summary = "Get WIP stages for an order")
    public ResponseEntity<java.util.List<WipStageResponse>> getWip(
            @AuthenticationPrincipal UserDetails user,
            @PathVariable Long id) {
        return ResponseEntity.ok(wipStageService.getStages(user.getUsername(), id));
    }

    @PutMapping("/{id}/wip/{wipId}/approve")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Approve a WIP stage")
    public ResponseEntity<WipStageResponse> approveWip(
            @AuthenticationPrincipal UserDetails user,
            @PathVariable Long id,
            @PathVariable Long wipId) {
        var req = new WipStageFeedbackRequest();
        req.setStatus(com.artmarket.entity.WipStageStatus.APPROVED);
        return ResponseEntity.ok(wipStageService.feedback(user.getUsername(), id, wipId, req));
    }

    @PutMapping("/{id}/wip/{wipId}/request-changes")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Request changes on a WIP stage")
    public ResponseEntity<WipStageResponse> requestWipChanges(
            @AuthenticationPrincipal UserDetails user,
            @PathVariable Long id,
            @PathVariable Long wipId,
            @RequestBody(required = false) WipStageFeedbackRequest request) {
        if (request == null) request = new WipStageFeedbackRequest();
        request.setStatus(com.artmarket.entity.WipStageStatus.CHANGES_REQUESTED);
        return ResponseEntity.ok(wipStageService.feedback(user.getUsername(), id, wipId, request));
    }

    @PostMapping("/{id}/review")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Leave a review (only after COMPLETED)")
    public ResponseEntity<ReviewResponse> review(
            @AuthenticationPrincipal UserDetails user,
            @PathVariable Long id,
            @Valid @RequestBody ReviewRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(reviewService.createReview(user.getUsername(), id, request));
    }
}
