package com.techstore.techstore_api.controller;

import com.techstore.techstore_api.service.AnalyticsService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

/**
 * Controller public pour le tracking des visiteurs.
 * Appelé depuis le frontend pour enregistrer l'activité des visiteurs anonymes et authentifiés.
 */
@RestController
@RequestMapping("/api/v1/visitor")
@RequiredArgsConstructor
public class VisitorTrackingController {

    private final AnalyticsService analyticsService;

    /**
     * Enregistrer l'activité d'un visiteur (anonyme ou authentifié)
     */
    @PostMapping("/track")
    public ResponseEntity<Void> track(
            @RequestBody VisitorTrackRequest request,
            HttpServletRequest httpRequest,
            Principal principal) {
        
        // Récupérer l'IP du client
        String ip = getClientIp(httpRequest);
        
        // Récupérer l'userId si authentifié
        Long userId = null;
        if (principal != null) {
            // TODO: récupérer l'ID user depuis principal.getName() (email)
            // Pour l'instant on laisse null, l'amélioration viendra avec l'intercepteur JWT
        }
        
        // Enregistrer l'activité
        analyticsService.trackVisitorActivity(
                request.getSessionId(),
                request.getPageUrl(),
                request.getUserAgent(),
                ip,
                request.getSource(),
                userId
        );
        
        return ResponseEntity.ok().build();
    }

    /**
     * Récupérer l'IP réelle du client (gère les proxies/load balancers)
     */
    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        // Si plusieurs IPs (proxy chain), prendre la première
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }

    @Data
    public static class VisitorTrackRequest {
        private String sessionId;
        private String pageUrl;
        private String userAgent;
        private String source; // utm_source, referrer, ou "direct"
    }
}
