package com.artmarket.controller;

import com.artmarket.dto.response.FavoriteResponse;
import com.artmarket.service.FavoriteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/favorites")
@RequiredArgsConstructor
@Tag(name = "Favorites", description = "Artist wishlist / favorites")
public class FavoriteController {

    private final FavoriteService favoriteService;

    @GetMapping
    @Operation(summary = "Get my favourite artists")
    public ResponseEntity<List<FavoriteResponse>> getMyFavorites(
            @AuthenticationPrincipal UserDetails user) {
        return ResponseEntity.ok(favoriteService.getMyFavorites(user.getUsername()));
    }

    @PostMapping("/{artistId}")
    @Operation(summary = "Add artist to favourites")
    public ResponseEntity<FavoriteResponse> addFavorite(
            @AuthenticationPrincipal UserDetails user,
            @PathVariable Long artistId) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(favoriteService.addFavorite(user.getUsername(), artistId));
    }

    @DeleteMapping("/{artistId}")
    @Operation(summary = "Remove artist from favourites")
    public ResponseEntity<Void> removeFavorite(
            @AuthenticationPrincipal UserDetails user,
            @PathVariable Long artistId) {
        favoriteService.removeFavorite(user.getUsername(), artistId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{artistId}/check")
    @Operation(summary = "Check if artist is in your favourites")
    public ResponseEntity<Map<String, Boolean>> isFavorite(
            @AuthenticationPrincipal UserDetails user,
            @PathVariable Long artistId) {
        return ResponseEntity.ok(Map.of("favorite", favoriteService.isFavorite(user.getUsername(), artistId)));
    }
}
