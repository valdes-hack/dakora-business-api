package com.techstore.techstore_api.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * Entité pour le tracking des visiteurs anonymes et des sessions actives.
 * 
 * Utilisée pour :
 * - Compter les visiteurs actuellement actifs sur le site
 * - Analyser le trafic (pages vues, durée de session, source)
 * - Distinguer nouveaux visiteurs vs récurrents
 * 
 * Note : Respecte la vie privée - aucune donnée personnelle identifiable stockée.
 */
@Entity
@Table(name = "visitor_sessions", indexes = {
    @Index(name = "idx_session_id", columnList = "session_id"),
    @Index(name = "idx_last_activity", columnList = "last_activity_at"),
    @Index(name = "idx_expires_at", columnList = "expires_at")
})
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class VisitorSession {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Identifiant unique de session (UUID côté client, stocké dans localStorage)
     */
    @Column(name = "session_id", nullable = false, unique = true, length = 64)
    private String sessionId;

    /**
     * Type de visiteur
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private VisitorType type = VisitorType.ANONYMOUS;

    /**
     * User ID si le visiteur est authentifié (optionnel)
     */
    @Column(name = "user_id")
    private Long userId;

    /**
     * Première visite (pour distinguer nouveau vs récurrent)
     */
    @Builder.Default
    @Column(name = "is_first_visit")
    private boolean isFirstVisit = true;

    /**
     * Nombre de pages vues pendant cette session
     */
    @Builder.Default
    @Column(name = "page_views")
    private Integer pageViews = 0;

    /**
     * Dernière page visitée
     */
    @Column(name = "last_page_url", length = 500)
    private String lastPageUrl;

    /**
     * Source de trafic (utm_source, referrer, direct)
     */
    @Column(name = "traffic_source", length = 100)
    private String trafficSource;

    /**
     * User-Agent (pour statistiques navigateur/OS)
     */
    @Column(name = "user_agent", length = 500)
    private String userAgent;

    /**
     * IP anonymisée (dernier octet masqué, ex: 192.168.1.xxx)
     */
    @Column(name = "ip_anonymized", length = 45)
    private String ipAnonymized;

    /**
     * Timestamp de création de la session
     */
    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    /**
     * Dernière activité enregistrée
     */
    @Column(name = "last_activity_at", nullable = false)
    private LocalDateTime lastActivityAt;

    /**
     * Expiration de la session (par défaut 30 min d'inactivité)
     */
    @Column(name = "expires_at", nullable = false)
    private LocalDateTime expiresAt;

    /**
     * Type de visiteur
     */
    public enum VisitorType {
        ANONYMOUS,      // Visiteur non connecté
        AUTHENTICATED,  // Client connecté
        ADMIN          // Administrateur (pour filtrer des stats)
    }
}
