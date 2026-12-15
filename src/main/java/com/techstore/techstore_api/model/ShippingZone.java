package com.techstore.techstore_api.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "shipping_zones")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class ShippingZone {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String zoneName;      // Ex: Akwa
    private String city;          // Ex: Douala
    private String neighborhood;  // Ex: Bonamoussadi
    private String region;        // Ex: Littoral
    @Builder.Default
    private String country = "Cameroun";
    @Column(columnDefinition = "TEXT")
    private String description;
    private BigDecimal deliveryFee;
    private Integer estimatedDays;
    @Builder.Default
    private boolean isActive = true;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
}