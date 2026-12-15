package com.techstore.techstore_api.dto.response;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class ShippingZoneResponse {
    private Long id;
    private String zoneName;
    private String city;
    private String neighborhood;
    private String region;
    private String country;
    private String description;
    private BigDecimal deliveryFee;
    private Integer estimatedDays;
    private boolean isActive;
    private LocalDateTime createdAt;
}