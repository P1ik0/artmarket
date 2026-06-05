package com.artmarket.repository;

import com.artmarket.entity.ServiceExtra;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ServiceExtraRepository extends JpaRepository<ServiceExtra, Long> {
    List<ServiceExtra> findByServiceIdOrderBySortOrderAsc(Long serviceId);
}
