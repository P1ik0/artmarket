package com.artmarket.repository;

import com.artmarket.entity.ArtistWishlistItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ArtistWishlistItemRepository extends JpaRepository<ArtistWishlistItem, Long> {
    List<ArtistWishlistItem> findByArtistProfileIdOrderByCreatedAtDesc(Long artistProfileId);
}
