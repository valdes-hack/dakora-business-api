package com.techstore.techstore_api.service.impl;

import com.techstore.techstore_api.dto.request.ShippingZoneRequest;
import com.techstore.techstore_api.dto.response.ShippingZoneResponse;
import com.techstore.techstore_api.exception.ResourceNotFoundException;
import com.techstore.techstore_api.model.ShippingZone;
import com.techstore.techstore_api.repository.ShippingZoneRepository;
import com.techstore.techstore_api.service.ShippingZoneService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ShippingZoneServiceImpl implements ShippingZoneService {

    private final ShippingZoneRepository shippingZoneRepository;

    @Override
    public List<ShippingZone> getAllActiveZones() {
        return shippingZoneRepository.findByIsActiveTrue();
    }

    @Override
    public List<ShippingZoneResponse> getAllZones() {
        return shippingZoneRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public ShippingZoneResponse createZone(ShippingZoneRequest request) {
        ShippingZone zone = ShippingZone.builder()
                .zoneName(request.getZoneName())
                .city(request.getCity())
                .neighborhood(request.getNeighborhood())
                .region(request.getRegion())
                .country(request.getCountry() != null ? request.getCountry() : "Cameroun")
                .description(request.getDescription())
                .deliveryFee(request.getDeliveryFee())
                .estimatedDays(request.getEstimatedDays())
                .isActive(request.getIsActive() != null ? request.getIsActive() : true)
                .build();
        return mapToResponse(shippingZoneRepository.save(zone));
    }

    @Override
    @Transactional
    public ShippingZoneResponse updateZone(Long id, ShippingZoneRequest request) {
        ShippingZone zone = shippingZoneRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Zone introuvable : " + id));
        if (request.getZoneName() != null) zone.setZoneName(request.getZoneName());
        if (request.getCity() != null) zone.setCity(request.getCity());
        if (request.getNeighborhood() != null) zone.setNeighborhood(request.getNeighborhood());
        if (request.getRegion() != null) zone.setRegion(request.getRegion());
        if (request.getCountry() != null) zone.setCountry(request.getCountry());
        if (request.getDescription() != null) zone.setDescription(request.getDescription());
        if (request.getDeliveryFee() != null) zone.setDeliveryFee(request.getDeliveryFee());
        if (request.getEstimatedDays() != null) zone.setEstimatedDays(request.getEstimatedDays());
        if (request.getIsActive() != null) zone.setActive(request.getIsActive());
        return mapToResponse(shippingZoneRepository.save(zone));
    }

    @Override
    @Transactional
    public void deleteZone(Long id) {
        if (!shippingZoneRepository.existsById(id)) {
            throw new ResourceNotFoundException("Zone introuvable : " + id);
        }
        shippingZoneRepository.deleteById(id);
    }

    @Override
    @Transactional
    public void toggleZoneStatus(Long id) {
        ShippingZone zone = shippingZoneRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Zone introuvable : " + id));
        zone.setActive(!zone.isActive());
        shippingZoneRepository.save(zone);
    }

    private ShippingZoneResponse mapToResponse(ShippingZone zone) {
        return ShippingZoneResponse.builder()
                .id(zone.getId())
                .zoneName(zone.getZoneName())
                .city(zone.getCity())
                .neighborhood(zone.getNeighborhood())
                .region(zone.getRegion())
                .country(zone.getCountry())
                .description(zone.getDescription())
                .deliveryFee(zone.getDeliveryFee())
                .estimatedDays(zone.getEstimatedDays())
                .isActive(zone.isActive())
                .createdAt(zone.getCreatedAt())
                .build();
    }
}