package com.artmarket.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "artist_payment_methods")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ArtistPaymentMethod {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "artist_profile_id", nullable = false)
    private ArtistProfile artistProfile;

    @Column(nullable = false, length = 100)
    private String label;

    @Column(nullable = false, length = 500)
    private String details;

    @Column(name = "sort_order", nullable = false)
    @Builder.Default
    private int sortOrder = 0;
}
