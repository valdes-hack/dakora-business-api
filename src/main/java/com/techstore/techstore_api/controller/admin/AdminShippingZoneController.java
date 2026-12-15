package com.techstore.techstore_api.controller.admin;

import com.techstore.techstore_api.dto.request.ShippingZoneRequest;
import com.techstore.techstore_api.dto.response.ApiResponse;
import com.techstore.techstore_api.dto.response.ShippingZoneResponse;
import com.techstore.techstore_api.service.ShippingZoneService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/v1/admin/shipping-zones")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminShippingZoneController {

    private final ShippingZoneService shippingZoneService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<ShippingZoneResponse>>> getAllZones() {
        return ResponseEntity.ok(ApiResponse.<List<ShippingZoneResponse>>builder()
                .status("success").code(200)
                .message("Zones recuperees")
                .timestamp(LocalDateTime.now())
                .data(shippingZoneService.getAllZones())
                .build());
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ShippingZoneResponse>> createZone(@RequestBody ShippingZoneRequest request) {
        return ResponseEntity.ok(ApiResponse.<ShippingZoneResponse>builder()
                .status("success").code(201)
                .message("Zone creee")
                .timestamp(LocalDateTime.now())
                .data(shippingZoneService.createZone(request))
                .build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ShippingZoneResponse>> updateZone(
            @PathVariable Long id, @RequestBody ShippingZoneRequest request) {
        return ResponseEntity.ok(ApiResponse.<ShippingZoneResponse>builder()
                .status("success").code(200)
                .message("Zone mise a jour")
                .timestamp(LocalDateTime.now())
                .data(shippingZoneService.updateZone(id, request))
                .build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteZone(@PathVariable Long id) {
        shippingZoneService.deleteZone(id);
        return ResponseEntity.ok(ApiResponse.<Void>builder()
                .status("success").code(200)
                .message("Zone supprimee")
                .timestamp(LocalDateTime.now())
                .build());
    }

    @PatchMapping("/{id}/toggle")
    public ResponseEntity<ApiResponse<Void>> toggleZone(@PathVariable Long id) {
        shippingZoneService.toggleZoneStatus(id);
        return ResponseEntity.ok(ApiResponse.<Void>builder()
                .status("success").code(200)
                .message("Statut mis a jour")
                .timestamp(LocalDateTime.now())
                .build());
    }
}