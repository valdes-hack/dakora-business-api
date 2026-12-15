package com.techstore.techstore_api.dto.request;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class ShippingZoneRequest {
    private String zoneName;
    private String city;
    private String neighborhood;
    private String region;
    private String country;
    private String description;
    private BigDecimal deliveryFee;
    private Integer estimatedDays;
    private Boolean isActive;
}