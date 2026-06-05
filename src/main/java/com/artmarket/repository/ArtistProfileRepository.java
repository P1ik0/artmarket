package com.artmarket.repository;

import com.artmarket.entity.ArtistProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface ArtistProfileRepository extends JpaRepository<ArtistProfile, Long> {

    Optional<ArtistProfile> findByUserId(Long userId);

    @Query(value = """
        SELECT DISTINCT ap.*
        FROM artist_profiles ap
        LEFT JOIN portfolio_items pi ON ap.id = pi.artist_id
        WHERE ('' = :search
               OR LOWER(ap.display_name) LIKE LOWER('%' || :search || '%')
               OR LOWER(ap.bio)         LIKE LOWER('%' || :search || '%'))
          AND ('' = :category OR pi.category = :category)
          AND (:minRating IS NULL OR ap.avg_rating >= :minRating)
          AND (:maxPrice  IS NULL OR EXISTS (
                SELECT 1 FROM services s
                WHERE s.artist_id = ap.id AND s.is_active = true AND s.price <= :maxPrice))
          AND (:minPrice  IS NULL OR EXISTS (
                SELECT 1 FROM services s
                WHERE s.artist_id = ap.id AND s.is_active = true AND s.price >= :minPrice))
          AND (:openOnly IS NULL OR :openOnly = false OR ap.is_open_for_commissions = true)
        """, nativeQuery = true)
    List<ArtistProfile> findWithFilters(
            @Param("search") String search,
            @Param("category") String category,
            @Param("minRating") Double minRating,
            @Param("maxPrice") BigDecimal maxPrice,
            @Param("minPrice") BigDecimal minPrice,
            @Param("openOnly") Boolean openOnly
    );
}
