package com.techstore.techstore_api.service.impl;

import com.techstore.techstore_api.dto.response.AnalyticsResponse;
import com.techstore.techstore_api.model.VisitorSession;
import com.techstore.techstore_api.repository.VisitorSessionRepository;
import com.techstore.techstore_api.service.AnalyticsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class AnalyticsServiceImpl implements AnalyticsService {

    private final VisitorSessionRepository visitorSessionRepository;

    @Override
    @Transactional(readOnly = true)
    public AnalyticsResponse getAnalytics() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime startOfDay = now.toLocalDate().atStartOfDay();

        // Compteurs sessions actives
        long activeTotal = visitorSessionRepository.countActiveSessions(now);
        long activeAnonymous = visitorSessionRepository.countActiveSessionsByType(now, VisitorSession.VisitorType.ANONYMOUS);
        long activeAuthenticated = visitorSessionRepository.countActiveSessionsByType(now, VisitorSession.VisitorType.AUTHENTICATED);
        long activeAdmin = visitorSessionRepository.countActiveSessionsByType(now, VisitorSession.VisitorType.ADMIN);

        // Statistiques aujourd'hui (requête ciblée sur la journée au lieu de findAll())
        List<VisitorSession> todaySessions = visitorSessionRepository.findByCreatedAtAfter(startOfDay);
        long sessionsToday = todaySessions.size();
        
        long newToday = visitorSessionRepository.countNewVisitorsToday(startOfDay);
        long returningToday = sessionsToday - newToday;

        // Pages vues
        long totalPageViews = todaySessions.stream()
                .mapToLong(s -> s.getPageViews() != null ? s.getPageViews() : 0)
                .sum();
        
        double avgPageViews = sessionsToday > 0 ? (double) totalPageViews / sessionsToday : 0;

        // Sources de trafic
        List<Object[]> trafficStats = visitorSessionRepository.getTrafficSourceStats(startOfDay);
        Map<String, Long> trafficSources = new HashMap<>();
        for (Object[] stat : trafficStats) {
            String source = stat[0] != null ? (String) stat[0] : "direct";
            Long count = (Long) stat[1];
            trafficSources.put(source, count);
        }

        // Top pages (implémentation simplifiée - peut être améliorée avec un group by)
        Map<String, Long> topPages = new HashMap<>();
        todaySessions.stream()
                .filter(s -> s.getLastPageUrl() != null)
                .forEach(s -> {
                    String page = s.getLastPageUrl();
                    topPages.put(page, topPages.getOrDefault(page, 0L) + 1);
                });

        return AnalyticsResponse.builder()
                .activeVisitors(activeTotal)
                .anonymousVisitors(activeAnonymous)
                .authenticatedUsers(activeAuthenticated)
                .adminSessions(activeAdmin)
                .totalSessionsToday(sessionsToday)
                .newVisitorsToday(newToday)
                .returningVisitorsToday(returningToday)
                .totalPageViewsToday(totalPageViews)
                .avgPageViewsPerSession(avgPageViews)
                .trafficSources(trafficSources)
                .topPages(topPages)
                .build();
    }

    @Override
    @Transactional
    public void trackVisitorActivity(String sessionId, String pageUrl, String userAgent, String ip, String source, Long userId, boolean adminUser) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime expiresAt = now.plusMinutes(30); // Session expire après 30 min d'inactivité

        VisitorSession session = visitorSessionRepository.findBySessionId(sessionId)
                .orElseGet(() -> VisitorSession.builder()
                        .sessionId(sessionId)
                        .type(userId != null ? VisitorSession.VisitorType.AUTHENTICATED : VisitorSession.VisitorType.ANONYMOUS)
                        .userId(userId)
                        .isFirstVisit(true)
                        .pageViews(0)
                        .trafficSource(source != null ? source : "direct")
                        .userAgent(userAgent)
                        .ipAnonymized(anonymizeIp(ip))
                        .createdAt(now)
                        .lastActivityAt(now)
                        .expiresAt(expiresAt)
                        .build());

        // Mise à jour de l'activité
        session.setLastActivityAt(now);
        session.setExpiresAt(expiresAt);
        session.setLastPageUrl(pageUrl);
        session.setPageViews(session.getPageViews() + 1);

        // Si l'utilisateur se connecte pendant sa session anonyme, mettre à jour le type
        if (userId != null && session.getType() == VisitorSession.VisitorType.ANONYMOUS) {
            session.setType(VisitorSession.VisitorType.AUTHENTICATED);
            session.setUserId(userId);
        }

        // Une session d'administrateur est identifiée comme telle (exclue des stats clients)
        if (adminUser) {
            session.setType(VisitorSession.VisitorType.ADMIN);
        }

        visitorSessionRepository.save(session);
    }

    @Override
    @Transactional
    @Scheduled(fixedRate = 300000) // Toutes les 5 minutes
    public void cleanupExpiredSessions() {
        LocalDateTime now = LocalDateTime.now();
        int deleted = visitorSessionRepository.deleteExpiredSessions(now);
        if (deleted > 0) {
            log.info("🧹 Nettoyage sessions expirées : {} session(s) supprimée(s)", deleted);
        }
    }

    /**
     * Anonymise une adresse IP en masquant le dernier octet
     * Ex: 192.168.1.42 → 192.168.1.xxx
     */
    private String anonymizeIp(String ip) {
        if (ip == null || ip.isEmpty()) return "unknown";
        try {
            String[] parts = ip.split("\\.");
            if (parts.length == 4) {
                return parts[0] + "." + parts[1] + "." + parts[2] + ".xxx";
            }
            // IPv6 : anonymiser les 4 derniers blocs
            if (ip.contains(":")) {
                String[] blocks = ip.split(":");
                if (blocks.length >= 4) {
                    StringBuilder sb = new StringBuilder();
                    for (int i = 0; i < blocks.length - 4; i++) {
                        sb.append(blocks[i]).append(":");
                    }
                    sb.append("xxxx:xxxx:xxxx:xxxx");
                    return sb.toString();
                }
            }
            return "anonymized";
        } catch (Exception e) {
            return "anonymized";
        }
    }
}
