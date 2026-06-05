package com.artmarket.repository;

import com.artmarket.entity.OrderExtra;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface OrderExtraRepository extends JpaRepository<OrderExtra, Long> {
    List<OrderExtra> findByOrderId(Long orderId);
}
