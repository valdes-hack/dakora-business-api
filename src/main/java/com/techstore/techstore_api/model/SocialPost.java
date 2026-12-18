package com.techstore.techstore_api.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Une opération de publication multiréseaux lancée depuis l'administration.
 * Conserve la sélection de produits, les plateformes visées, le contenu rédigé
 * et le résultat détaillé par plateforme (historique complet).
 */
@Entity
@Table(name = "social_posts")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class SocialPost {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ElementCollection
    @CollectionTable(name = "social_post_products", joinColumns = @JoinColumn(name = "post_id"))
    @Column(name = "product_id")
    @Builder.Default
    private List<Long> productIds = new ArrayList<>();

    @ElementCollection(targetClass = SocialPlatform.class, fetch = FetchType.EAGER)
    @CollectionTable(name = "social_post_platforms", joinColumns = @JoinColumn(name = "post_id"))
    @Enumerated(EnumType.STRING)
    @Column(name = "platform")
    @Builder.Default
    private List<SocialPlatform> platforms = new ArrayList<>();

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(length = 500)
    private String hashtags;

    @Column(length = 500)
    private String callToAction;

    @OneToMany(mappedBy = "post", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<SocialPostResult> results = new ArrayList<>();

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
}
