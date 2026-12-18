package com.techstore.techstore_api.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * Résultat d'une publication pour UNE plateforme donnée.
 * Statuts honnêtes : PUBLISHED uniquement si la plateforme a confirmé,
 * FAILED avec l'erreur de l'API, NOT_SUPPORTED pour la publication assistée.
 */
@Entity
@Table(name = "social_post_results")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class SocialPostResult {

    public enum Status { PUBLISHED, FAILED, NOT_SUPPORTED }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "post_id", nullable = false)
    private SocialPost post;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private SocialPlatform platform;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Status status;

    /** Lien public vers la publication, quand la plateforme le renvoie */
    @Column(length = 500)
    private String postUrl;

    /** Message d'erreur ou explication de la limitation, montré à l'administrateur */
    @Column(columnDefinition = "TEXT")
    private String message;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
}
