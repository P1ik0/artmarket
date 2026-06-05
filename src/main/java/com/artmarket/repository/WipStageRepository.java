package com.artmarket.repository;

import com.artmarket.entity.WipStage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface WipStageRepository extends JpaRepository<WipStage, Long> {
    List<WipStage> findByOrderIdOrderByCreatedAtAsc(Long orderId);
}
