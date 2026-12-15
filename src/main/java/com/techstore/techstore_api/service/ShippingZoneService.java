package com.techstore.techstore_api.service;

import com.techstore.techstore_api.dto.request.ShippingZoneRequest;
import com.techstore.techstore_api.dto.response.ShippingZoneResponse;
import com.techstore.techstore_api.model.ShippingZone;
import java.util.List;

public interface ShippingZoneService {
    List<ShippingZone> getAllActiveZones();
    List<ShippingZoneResponse> getAllZones();
    ShippingZoneResponse createZone(ShippingZoneRequest request);
    ShippingZoneResponse updateZone(Long id, ShippingZoneRequest request);
    void deleteZone(Long id);
    void toggleZoneStatus(Long id);
}