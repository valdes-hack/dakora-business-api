package com.techstore.techstore_api.repository;

import com.techstore.techstore_api.model.VisitorSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface VisitorSessionRepository extends JpaRepository<VisitorSession, Long> {

    /**
     * Trouver une session par son ID
     */
    Optional<VisitorSession> findBySessionId(String sessionId);

    /**
     * Compter les sessions actives (non expirées)
     */
    @Query("SELECT COUNT(v) FROM VisitorSession v WHERE v.expiresAt > :now")
    long countActiveSessions(@Param("now") LocalDateTime now);

    /**
     * Compter les sessions actives par type
     */
    @Query("SELECT COUNT(v) FROM VisitorSession v WHERE v.expiresAt > :now AND v.type = :type")
    long countActiveSessionsByType(@Param("now") LocalDateTime now, @Param("type") VisitorSession.VisitorType type);

    /**
     * Lister toutes les sessions actives
     */
    @Query("SELECT v FROM VisitorSession v WHERE v.expiresAt > :now ORDER BY v.lastActivityAt DESC")
    List<VisitorSession> findActiveSessions(@Param("now") LocalDateTime now);

    /**
     * Supprimer les sessions expirées (nettoyage automatique)
     */
    @Modifying
    @Query("DELETE FROM VisitorSession v WHERE v.expiresAt < :now")
    int deleteExpiredSessions(@Param("now") LocalDateTime now);

    /**
     * Compter les nouvelles sessions (première visite) aujourd'hui
     */
    @Query("SELECT COUNT(v) FROM VisitorSession v WHERE v.isFirstVisit = true AND v.createdAt >= :startOfDay")
    long countNewVisitorsToday(@Param("startOfDay") LocalDateTime startOfDay);

    /**
     * Sessions créées aujourd'hui
     */
    List<VisitorSession> findByCreatedAtAfter(LocalDateTime startOfDay);

    /**
     * Statistiques des sources de trafic
     */
    @Query("SELECT v.trafficSource, COUNT(v) FROM VisitorSession v WHERE v.createdAt >= :since GROUP BY v.trafficSource")
    List<Object[]> getTrafficSourceStats(@Param("since") LocalDateTime since);
}
