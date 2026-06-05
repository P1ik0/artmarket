package com.artmarket.entity;

import jakarta.persistence.*;
import lombok.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Artist profile — one-to-one with User (ARTIST role).
 * Builder pattern for construction; collections initialised to avoid NPEs.
 */
@Entity
@Table(name = "artist_profiles")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ArtistProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(name = "display_name", nullable = false, length = 100)
    private String displayName;

    @Column(columnDefinition = "TEXT")
    private String bio;

    @Column(name = "avatar_url", length = 500)
    private String avatarUrl;

    @Column(name = "banner_url", length = 500)
    private String bannerUrl;

    @Column(name = "tos_text", columnDefinition = "TEXT")
    private String tosText;

    @Column(name = "commission_slots_total", nullable = false)
    @Builder.Default
    private int commissionSlotsTotal = 5;

    @Column(name = "commission_slots_used", nullable = false)
    @Builder.Default
    private int commissionSlotsUsed = 0;

    @Column(name = "instagram_url", length = 300)
    private String instagramUrl;

    @Column(name = "telegram_url", length = 300)
    private String telegramUrl;

    @Column(name = "avg_rating")
    @Builder.Default
    private Double avgRating = 0.0;

    @Column(name = "total_orders")
    @Builder.Default
    private Integer totalOrders = 0;

    @OneToMany(mappedBy = "artistProfile", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @Builder.Default
    private List<PortfolioItem> portfolioItems = new ArrayList<>();

    @Column(name = "is_open_for_commissions", nullable = false)
    @Builder.Default
    private boolean isOpenForCommissions = true;

    @OneToMany(mappedBy = "artistProfile", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @Builder.Default
    private List<ArtistService> services = new ArrayList<>();
}
