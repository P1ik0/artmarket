package com.artmarket.repository;

import com.artmarket.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByClientIdOrderByCreatedAtDesc(Long clientId);
    List<Order> findByArtistIdOrderByCreatedAtDesc(Long artistProfileId);
}
