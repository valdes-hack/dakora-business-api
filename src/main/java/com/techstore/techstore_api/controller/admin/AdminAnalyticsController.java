package com.techstore.techstore_api.controller.admin;

import com.techstore.techstore_api.dto.response.AnalyticsResponse;
import com.techstore.techstore_api.dto.response.ApiResponse;
import com.techstore.techstore_api.repository.UserRepository;
import com.techstore.techstore_api.service.AnalyticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Controller pour les statistiques analytics admin
 */
@RestController
@RequestMapping("/api/v1/admin/analytics")
@RequiredArgsConstructor
@PreAuthorize("hasAuthority('ROLE_ADMIN')")
public class AdminAnalyticsController {

    private final AnalyticsService analyticsService;
    private final UserRepository userRepository;

    /**
     * Obtenir les statistiques complètes (visiteurs actifs, sessions, sources trafic, etc.)
     */
    @GetMapping
    public ResponseEntity<ApiResponse<AnalyticsResponse>> getAnalytics() {
        AnalyticsResponse analytics = analyticsService.getAnalytics();
        
        return ResponseEntity.ok(ApiResponse.<AnalyticsResponse>builder()
                .status("success")
                .code(200)
                .message("Statistiques analytics récupérées")
                .data(analytics)
                .timestamp(LocalDateTime.now())
                .build());
    }
    
    /**
     * Obtenir le nombre d'utilisateurs en ligne (activité dans les 5 dernières minutes)
     */
    @GetMapping("/online-users")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getOnlineUsers() {
        LocalDateTime fiveMinutesAgo = LocalDateTime.now().minusMinutes(5);
        long onlineCount = userRepository.countByLastActivityAtAfter(fiveMinutesAgo);
        
        Map<String, Object> response = new HashMap<>();
        response.put("onlineUsers", onlineCount);
        response.put("threshold", "5 minutes");
        response.put("timestamp", LocalDateTime.now());
        
        return ResponseEntity.ok(ApiResponse.<Map<String, Object>>builder()
                .status("success")
                .code(200)
                .message("Utilisateurs en ligne récupérés")
                .data(response)
                .timestamp(LocalDateTime.now())
                .build());
    }
}