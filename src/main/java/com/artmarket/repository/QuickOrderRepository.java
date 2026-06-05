package com.artmarket.repository;

import com.artmarket.entity.QuickOrderRequest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface QuickOrderRepository extends JpaRepository<QuickOrderRequest, Long> {
    List<QuickOrderRequest> findByArtistIdOrderByCreatedAtDesc(Long artistId);
}
