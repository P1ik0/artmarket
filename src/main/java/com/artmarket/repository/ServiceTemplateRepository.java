package com.artmarket.repository;

import com.artmarket.entity.ServiceTemplate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ServiceTemplateRepository extends JpaRepository<ServiceTemplate, Long> {

    List<ServiceTemplate> findByCategoryOrderByTitle(String category);
}
