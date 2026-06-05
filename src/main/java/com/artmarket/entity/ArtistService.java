package com.artmarket.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

/**
 * A service/commission offering by an artist (maps to "services" table).
 * Builder pattern for safe multi-field construction.
 */
@Entity
@Table(name = "services")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ArtistService {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "artist_id", nullable = false)
    private ArtistProfile artistProfile;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @Column(nullable = false, length = 10)
    @Builder.Default
    private String currency = "USD";

    @Column(name = "delivery_days")
    private Integer deliveryDays;

    @Column(name = "deadline_flexible", nullable = false)
    @Builder.Default
    private boolean deadlineFlexible = false;

    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private boolean isActive = true;

    @OneToMany(mappedBy = "service", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @Builder.Default
    private java.util.List<ServiceExtra> extras = new java.util.ArrayList<>();
}
