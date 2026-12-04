package com.techstore.techstore_api.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AnalyticsResponse {
    
    // Compteurs visiteurs
    private long activeVisitors;        // Total visiteurs actifs (tous types)
    private long anonymousVisitors;     // Visiteurs non connectés
    private long authenticatedUsers;    // Clients connectés actifs
    private long adminSessions;         // Admins connectés (pour filtrage)
    
    // Statistiques sessions
    private long totalSessionsToday;
    private long newVisitorsToday;
    private long returningVisitorsToday;
    
    // Pages vues
    private long totalPageViewsToday;
    private double avgPageViewsPerSession;
    
    // Sources de trafic (ex: {"direct": 45, "google": 30, "facebook": 25})
    private Map<String, Long> trafficSources;
    
    // Top pages visitées aujourd'hui
    private Map<String, Long> topPages;
}
