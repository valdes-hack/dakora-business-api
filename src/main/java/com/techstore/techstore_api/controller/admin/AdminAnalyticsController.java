package com.techstore.techstore_api.controller.admin;

import com.techstore.techstore_api.dto.response.AnalyticsResponse;
import com.techstore.techstore_api.dto.response.ApiResponse;
import com.techstore.techstore_api.dto.response.VisitorSessionResponse;
import com.techstore.techstore_api.model.VisitorSession;
import com.techstore.techstore_api.repository.UserRepository;
import com.techstore.techstore_api.repository.VisitorSessionRepository;
import com.techstore.techstore_api.service.AnalyticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Controller pour les statistiques analytics admin
 */
@RestController
@RequestMapping("/api/v1/admin/analytics")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN','SAV_AGENT')")
public class AdminAnalyticsController {

    private final AnalyticsService analyticsService;
    private final UserRepository userRepository;
    private final VisitorSessionRepository visitorSessionRepository;

    /**
     * Sessions visiteurs actives (30 dernières minutes) :
     * qui est sur le site maintenant, sur quelle page, depuis quel appareil et quelle source.
     */
    @GetMapping("/visitor-sessions")
    public ResponseEntity<ApiResponse<List<VisitorSessionResponse>>> getActiveVisitorSessions() {
        List<VisitorSessionResponse> sessions = visitorSessionRepository
                .findActiveSessions(LocalDateTime.now()).stream()
                .map(this::mapSession)
                .collect(Collectors.toList());

        return ResponseEntity.ok(ApiResponse.<List<VisitorSessionResponse>>builder()
                .status("success")
                .code(200)
                .message("Sessions visiteurs actives récupérées")
                .data(sessions)
                .timestamp(LocalDateTime.now())
                .build());
    }

    private VisitorSessionResponse mapSession(VisitorSession s) {
        return VisitorSessionResponse.builder()
                .id(s.getId())
                .sessionId(s.getSessionId() != null && s.getSessionId().length() > 8
                        ? s.getSessionId().substring(0, 8) + "…" : s.getSessionId())
                .type(s.getType() != null ? s.getType().name() : null)
                .userId(s.getUserId())
                .firstVisit(s.isFirstVisit())
                .pageViews(s.getPageViews())
                .lastPageUrl(s.getLastPageUrl())
                .trafficSource(s.getTrafficSource())
                .userAgent(s.getUserAgent())
                .ipAnonymized(s.getIpAnonymized())
                .createdAt(s.getCreatedAt())
                .lastActivityAt(s.getLastActivityAt())
                .expiresAt(s.getExpiresAt())
                .build();
    }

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