package com.artmarket.repository;

import com.artmarket.entity.ArtistPaymentMethod;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ArtistPaymentMethodRepository extends JpaRepository<ArtistPaymentMethod, Long> {
    List<ArtistPaymentMethod> findByArtistProfileIdOrderBySortOrderAsc(Long artistProfileId);
}
