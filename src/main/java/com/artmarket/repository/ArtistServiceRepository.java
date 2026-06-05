package com.artmarket.repository;

import com.artmarket.entity.ArtistService;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ArtistServiceRepository extends JpaRepository<ArtistService, Long> {
    List<ArtistService> findByArtistProfileIdAndIsActiveTrue(Long artistProfileId);
    List<ArtistService> findByArtistProfileId(Long artistProfileId);
}
