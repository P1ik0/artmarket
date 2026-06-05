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

    @Query("""
        SELECT DISTINCT ap FROM ArtistProfile ap
        LEFT JOIN ap.portfolioItems pi
        WHERE (CAST(:search AS String) IS NULL
               OR LOWER(ap.displayName) LIKE LOWER(CONCAT('%', CAST(:search AS String), '%'))
               OR LOWER(ap.bio) LIKE LOWER(CONCAT('%', CAST(:search AS String), '%')))
          AND (CAST(:category AS String) IS NULL OR pi.category = CAST(:category AS String))
          AND (:minRating IS NULL OR ap.avgRating >= :minRating)
          AND (:maxPrice IS NULL OR EXISTS (
                SELECT 1 FROM ArtistService srv WHERE srv.artistProfile = ap
                AND srv.isActive = true AND srv.price <= :maxPrice
              ))
          AND (:minPrice IS NULL OR EXISTS (
                SELECT 1 FROM ArtistService srv WHERE srv.artistProfile = ap
                AND srv.isActive = true AND srv.price >= :minPrice
              ))
          AND (:openOnly IS NULL OR :openOnly = false OR ap.isOpenForCommissions = true)
        """)
    List<ArtistProfile> findWithFilters(
            @Param("search") String search,
            @Param("category") String category,
            @Param("minRating") Double minRating,
            @Param("maxPrice") BigDecimal maxPrice,
            @Param("minPrice") BigDecimal minPrice,
            @Param("openOnly") Boolean openOnly
    );
}
