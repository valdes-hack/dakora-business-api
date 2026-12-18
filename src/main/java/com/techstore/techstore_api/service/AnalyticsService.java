package com.techstore.techstore_api.service;

import com.techstore.techstore_api.dto.response.AnalyticsResponse;

public interface AnalyticsService {
    
    /**
     * Obtenir les statistiques analytics complètes (visiteurs actifs, sessions, etc.)
     */
    AnalyticsResponse getAnalytics();
    
    /**
     * Enregistrer ou mettre à jour une session visiteur
     */
    void trackVisitorActivity(String sessionId, String pageUrl, String userAgent, String ip, String source, Long userId, boolean adminUser);
    
    /**
     * Nettoyer les sessions expirées (appelé par un scheduled task)
     */
    void cleanupExpiredSessions();
}
