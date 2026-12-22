package com.techstore.techstore_api.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "app_settings")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AppSetting {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    @Builder.Default
    private String siteName = "DAKORA BUSINESS";

    @Column(nullable = false)
    @Builder.Default
    private String contactEmail = "contact@dakorabusiness.com";

    @Column(nullable = false)
    @Builder.Default
    private String contactPhone = "+237 686 669 222";

    @Column(nullable = false)
    @Builder.Default
    private String contactAddress = "Cameroun";

    @Column(columnDefinition = "TEXT")
    private String logoUrl;

    @Column(columnDefinition = "TEXT")
    private String heroImageUrl;

    @jakarta.persistence.Convert(converter = com.techstore.techstore_api.util.StringListConverter.class)
    @Column(name = "hero_images_urls", columnDefinition = "TEXT")
    @Builder.Default
    private java.util.List<String> heroImagesUrls = new java.util.ArrayList<>();

    @Column(columnDefinition = "TEXT")
    private String heroVideoUrl;

    // ── Textes & Animations de la bannière d'accueil ──
    @Column(length = 255)
    @Builder.Default
    private String heroBadgeText = "Équipements Agricoles Pro";

    @Column(length = 500)
    @Builder.Default
    private String heroTitle = "Outils & Machines Agricoles";

    @Column(columnDefinition = "TEXT")
    @Builder.Default
    private String heroSubtitle = "Moteurs, débroussailleuses, motopompes, motoculteurs et machines agricoles de haute performance.";

    @Column(length = 100)
    @Builder.Default
    private String heroCtaText = "Découvrir";

    @Column(length = 255)
    @Builder.Default
    private String heroCtaUrl = "/catalog";

    @Column(length = 50)
    @Builder.Default
    private String heroAnimationType = "typewriter";

    @Builder.Default
    private Boolean heroShowLogo = true;

    @Builder.Default
    private Boolean heroShowAnimatedBrand = true;

    // ── Section « Nos produits favoris » (accueil) : animation & réglages ──
    @Column(length = 50)
    @Builder.Default
    private String favoritesAnimationType = "circular"; // circular|horizontal|autoscroll|coverflow|grid|rotation3d|none

    @Builder.Default
    private Integer favoritesSpeedMs = 3000;          // vitesse de rotation / défilement

    @Builder.Default
    private Integer favoritesTransitionMs = 700;      // durée de transition

    @Builder.Default
    private Integer favoritesCenterSize = 100;         // taille produit central (%)

    @Builder.Default
    private Integer favoritesSideSize = 70;            // taille produits latéraux (%)

    @Builder.Default
    private Integer favoritesGap = 40;                  // espacement (px)

    @Builder.Default
    private Boolean favoritesAutoScroll = true;        // défilement automatique

    @Builder.Default
    private String favoritesDirection = "left";         // left | right

    @Builder.Default
    private Integer favoritesVisibleCount = 3;          // produits visibles (circular : 3 fixes)

    @Builder.Default
    private Boolean favoritesEnabled = true;            // section activée

    @Column(length = 100)
    @Builder.Default
    private String favoritesTitle = "Nos produits favoris";

    @jakarta.persistence.Convert(converter = com.techstore.techstore_api.util.StringListConverter.class)
    @Column(name = "featured_product_ids", columnDefinition = "TEXT")
    @Builder.Default
    private java.util.List<String> featuredProductIds = new java.util.ArrayList<>();

    // ── Bannières Promotions & Collections ──
    @Column(columnDefinition = "TEXT")
    private String promoBannerUrl;

    @Column(columnDefinition = "TEXT")
    private String promoBannerVideoUrl;

    @Column(columnDefinition = "TEXT")
    private String defaultCollectionBannerUrl;

    @Column(columnDefinition = "TEXT")
    private String collectionBannerVideoUrl;

    @Column(columnDefinition = "TEXT")
    private String collectionsBannerImage;

    @Column(length = 500)
    @Builder.Default
    private String collectionsBannerTitle = "Découvrez nos collections exceptionnelles";

    @Column(columnDefinition = "TEXT")
    @Builder.Default
    private String collectionsBannerDesc = "Moteurs, débroussailleuses, motopompes, motoculteurs et machines agricoles livrés partout au Cameroun.";

    @Builder.Default
    private Boolean collectionsBannerEnabled = true;

    // ── Images Bento Accueil ──
    @Column(columnDefinition = "TEXT")
    @Builder.Default
    private String bentoPoultryImageUrl = "https://images.unsplash.com/photo-1530836369250-ef72a3f5cda8?auto=format&fit=crop&w=1200&q=80";

    @Column(columnDefinition = "TEXT")
    @Builder.Default
    private String bentoIncubatorImageUrl = "https://images.unsplash.com/photo-1592982537447-7440770cbfc9?auto=format&fit=crop&w=800&q=80";

    @Column(columnDefinition = "TEXT")
    @Builder.Default
    private String bentoFeedImageUrl = "https://images.unsplash.com/photo-1509391366360-2e959784a276?auto=format&fit=crop&w=800&q=80";

    @Column(columnDefinition = "TEXT")
    @Builder.Default
    private String bentoHealthImageUrl = "https://images.unsplash.com/photo-1416879595882-3373a0480b5b?auto=format&fit=crop&w=800&q=80";
}
