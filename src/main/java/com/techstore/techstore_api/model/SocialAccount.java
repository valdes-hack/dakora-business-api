package com.techstore.techstore_api.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

/**
 * Compte social connecté (ex : Page Facebook, compte Instagram professionnel).
 * Le jeton d'accès est chiffré au repos via SocialTokenCipher.
 */
@Entity
@Table(name = "social_accounts", uniqueConstraints = @UniqueConstraint(columnNames = {"platform", "external_id"}))
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class SocialAccount {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private SocialPlatform platform;

    /** Identifiant externe (id de Page Facebook, id utilisateur Instagram, etc.) */
    @Column(name = "external_id", nullable = false, length = 100)
    private String externalId;

    /** Nom lisible du compte connecté (nom de la Page, pseudo Instagram) */
    @Column(length = 150)
    private String accountName;

    /** Jeton d'accès chiffré (AES-GCM) */
    @Lob
    @Column(name = "access_token_enc", nullable = false)
    private String accessTokenEnc;

    /** Date de dernière vérification de validité du jeton */
    @Column(name = "last_checked_at")
    private LocalDateTime lastCheckedAt;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
