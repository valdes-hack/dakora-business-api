package com.techstore.techstore_api.model;

import com.techstore.techstore_api.util.LongListConverter;
import com.techstore.techstore_api.util.SocialPlatformListConverter;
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

    @Convert(converter = LongListConverter.class)
    @Column(name = "product_ids_json", columnDefinition = "TEXT")
    @Builder.Default
    private List<Long> productIds = new ArrayList<>();

    @Convert(converter = SocialPlatformListConverter.class)
    @Column(name = "platforms_json", columnDefinition = "TEXT")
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
