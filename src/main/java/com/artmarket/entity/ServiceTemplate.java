package com.artmarket.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

@Entity
@Table(name = "service_templates")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ServiceTemplate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String category;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "suggested_price_min", precision = 10, scale = 2)
    private BigDecimal suggestedPriceMin;

    @Column(name = "suggested_price_max", precision = 10, scale = 2)
    private BigDecimal suggestedPriceMax;

    @Column(name = "suggested_days")
    private Integer suggestedDays;

    @Column(length = 500)
    private String tags;
}
