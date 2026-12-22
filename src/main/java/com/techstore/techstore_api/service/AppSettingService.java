package com.techstore.techstore_api.service;

import com.techstore.techstore_api.model.AppSetting;
import com.techstore.techstore_api.repository.AppSettingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AppSettingService {

    private final AppSettingRepository appSettingRepository;

    @Transactional
    public AppSetting getSettings() {
        AppSetting settings;
        try {
            settings = appSettingRepository.findAll().stream().findFirst().orElseGet(() -> {
                AppSetting defaultSettings = new AppSetting();
                return appSettingRepository.save(defaultSettings);
            });
        } catch (Exception e) {
            // Log l'erreur complète pour debug
            System.err.println("❌ Erreur lors du chargement de app_settings : " + e.getClass().getName() + " - " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Impossible de charger les paramètres de l'application", e);
        }

        boolean modified = false;
        String upperName = settings.getSiteName() != null ? settings.getSiteName().toUpperCase() : "";
        if (settings.getSiteName() == null ||
            upperName.contains("ELECTRONIQUE") ||
            upperName.contains("TECHSTORE") ||
            upperName.contains("PEOC") ||
            upperName.contains("DOKORA")) {
            settings.setSiteName("DAKORA BUSINESS");
            modified = true;
        }
        if (settings.getContactEmail() == null ||
            settings.getContactEmail().toLowerCase().contains("techstore") ||
            settings.getContactEmail().toLowerCase().contains("peoc")) {
            settings.setContactEmail("contact@dakorabusiness.com");
            modified = true;
        }
        if (settings.getContactAddress() == null || settings.getContactAddress().toLowerCase().contains("douala")) {
            settings.setContactAddress("Cameroun");
            modified = true;
        }
        if (settings.getContactPhone() == null || settings.getContactPhone().equals("+237 600 000 000")) {
            settings.setContactPhone("+237 686 669 222");
            modified = true;
        }
        if (settings.getHeroBadgeText() == null || settings.getHeroBadgeText().isBlank()) {
            settings.setHeroBadgeText("Équipements Agricoles Pro");
            modified = true;
        }
        if (settings.getHeroTitle() == null || settings.getHeroTitle().isBlank()) {
            settings.setHeroTitle("Outils & Machines Agricoles");
            modified = true;
        }
        if (settings.getHeroSubtitle() == null || settings.getHeroSubtitle().isBlank()) {
            settings.setHeroSubtitle("Moteurs, débroussailleuses, motopompes, motoculteurs et machines agricoles de haute performance.");
            modified = true;
        }
        if (settings.getHeroCtaText() == null || settings.getHeroCtaText().isBlank()) {
            settings.setHeroCtaText("Découvrir");
            modified = true;
        }
        if (settings.getHeroCtaUrl() == null || settings.getHeroCtaUrl().isBlank()) {
            settings.setHeroCtaUrl("/catalog");
            modified = true;
        }
        if (settings.getHeroAnimationType() == null || settings.getHeroAnimationType().isBlank()) {
            settings.setHeroAnimationType("typewriter");
            modified = true;
        }
        if (settings.getHeroShowLogo() == null) {
            settings.setHeroShowLogo(true);
            modified = true;
        }
        if (settings.getHeroShowAnimatedBrand() == null) {
            settings.setHeroShowAnimatedBrand(true);
            modified = true;
        }
        if (settings.getFavoritesAnimationType() == null || settings.getFavoritesAnimationType().isBlank()) {
            settings.setFavoritesAnimationType("circular");
            modified = true;
        }
        if (settings.getFavoritesSpeedMs() == null || settings.getFavoritesSpeedMs() < 500) {
            settings.setFavoritesSpeedMs(3000);
            modified = true;
        }
        if (settings.getFavoritesTransitionMs() == null || settings.getFavoritesTransitionMs() < 0) {
            settings.setFavoritesTransitionMs(700);
            modified = true;
        }
        if (settings.getFavoritesCenterSize() == null || settings.getFavoritesCenterSize() < 20) {
            settings.setFavoritesCenterSize(100);
            modified = true;
        }
        if (settings.getFavoritesSideSize() == null || settings.getFavoritesSideSize() < 10) {
            settings.setFavoritesSideSize(70);
            modified = true;
        }
        if (settings.getFavoritesGap() == null || settings.getFavoritesGap() < 0) {
            settings.setFavoritesGap(40);
            modified = true;
        }
        if (settings.getFavoritesAutoScroll() == null) {
            settings.setFavoritesAutoScroll(true);
            modified = true;
        }
        if (settings.getFavoritesDirection() == null || settings.getFavoritesDirection().isBlank()) {
            settings.setFavoritesDirection("left");
            modified = true;
        }
        if (settings.getFavoritesVisibleCount() == null || settings.getFavoritesVisibleCount() < 2) {
            settings.setFavoritesVisibleCount(3);
            modified = true;
        }
        if (settings.getFavoritesEnabled() == null) {
            settings.setFavoritesEnabled(true);
            modified = true;
        }
        if (settings.getFavoritesTitle() == null || settings.getFavoritesTitle().isBlank()) {
            settings.setFavoritesTitle("Nos produits favoris");
            modified = true;
        }
        if (settings.getFeaturedProductIds() == null) {
            settings.setFeaturedProductIds(new java.util.ArrayList<>());
            modified = true;
        }
        if (settings.getCollectionsBannerTitle() == null || settings.getCollectionsBannerTitle().isBlank()) {
            settings.setCollectionsBannerTitle("Découvrez nos collections exceptionnelles");
            modified = true;
        }
        if (settings.getCollectionsBannerDesc() == null || settings.getCollectionsBannerDesc().isBlank()) {
            settings.setCollectionsBannerDesc("Moteurs, débroussailleuses, motopompes, motoculteurs et machines agricoles livrés partout au Cameroun.");
            modified = true;
        }
        if (settings.getCollectionsBannerEnabled() == null) {
            settings.setCollectionsBannerEnabled(true);
            modified = true;
        }
        if (settings.getBentoPoultryImageUrl() == null || settings.getBentoPoultryImageUrl().isBlank()) {
            settings.setBentoPoultryImageUrl("https://images.unsplash.com/photo-1530836369250-ef72a3f5cda8?auto=format&fit=crop&w=1200&q=80");
            modified = true;
        }
        if (settings.getBentoIncubatorImageUrl() == null || settings.getBentoIncubatorImageUrl().isBlank()) {
            settings.setBentoIncubatorImageUrl("https://images.unsplash.com/photo-1592982537447-7440770cbfc9?auto=format&fit=crop&w=800&q=80");
            modified = true;
        }
        if (settings.getBentoFeedImageUrl() == null || settings.getBentoFeedImageUrl().isBlank()) {
            settings.setBentoFeedImageUrl("https://images.unsplash.com/photo-1509391366360-2e959784a276?auto=format&fit=crop&w=800&q=80");
            modified = true;
        }
        if (settings.getBentoHealthImageUrl() == null || settings.getBentoHealthImageUrl().isBlank()) {
            settings.setBentoHealthImageUrl("https://images.unsplash.com/photo-1416879595882-3373a0480b5b?auto=format&fit=crop&w=800&q=80");
            modified = true;
        }

        if (modified) {
            settings = appSettingRepository.save(settings);
        }
        return settings;
    }

    @Transactional
    public AppSetting updateSettings(AppSetting newSettings) {
        AppSetting current = getSettings();
        if (newSettings.getSiteName() != null && !newSettings.getSiteName().isBlank()) {
            current.setSiteName(newSettings.getSiteName());
        }
        if (newSettings.getContactEmail() != null && !newSettings.getContactEmail().isBlank()) {
            current.setContactEmail(newSettings.getContactEmail());
        }
        if (newSettings.getContactPhone() != null && !newSettings.getContactPhone().isBlank()) {
            current.setContactPhone(newSettings.getContactPhone());
        }
        if (newSettings.getContactAddress() != null && !newSettings.getContactAddress().isBlank()) {
            current.setContactAddress(newSettings.getContactAddress());
        }
        if (newSettings.getLogoUrl() != null) {
            current.setLogoUrl(newSettings.getLogoUrl());
        }
        if (newSettings.getHeroImageUrl() != null) {
            current.setHeroImageUrl(newSettings.getHeroImageUrl());
        }
        if (newSettings.getHeroImagesUrls() != null) {
            if (current.getHeroImagesUrls() == null) {
                current.setHeroImagesUrls(new java.util.ArrayList<>());
            }
            current.getHeroImagesUrls().clear();
            current.getHeroImagesUrls().addAll(newSettings.getHeroImagesUrls());
        }
        if (newSettings.getHeroVideoUrl() != null) {
            current.setHeroVideoUrl(newSettings.getHeroVideoUrl());
        }

        // Textes & Animations Hero
        if (newSettings.getHeroBadgeText() != null) current.setHeroBadgeText(newSettings.getHeroBadgeText());
        if (newSettings.getHeroTitle() != null) current.setHeroTitle(newSettings.getHeroTitle());
        if (newSettings.getHeroSubtitle() != null) current.setHeroSubtitle(newSettings.getHeroSubtitle());
        if (newSettings.getHeroCtaText() != null) current.setHeroCtaText(newSettings.getHeroCtaText());
        if (newSettings.getHeroCtaUrl() != null) current.setHeroCtaUrl(newSettings.getHeroCtaUrl());
        if (newSettings.getHeroAnimationType() != null) current.setHeroAnimationType(newSettings.getHeroAnimationType());
        if (newSettings.getHeroShowLogo() != null) current.setHeroShowLogo(newSettings.getHeroShowLogo());
        if (newSettings.getHeroShowAnimatedBrand() != null) current.setHeroShowAnimatedBrand(newSettings.getHeroShowAnimatedBrand());

        // Favoris & animations
        if (newSettings.getFavoritesAnimationType() != null) current.setFavoritesAnimationType(newSettings.getFavoritesAnimationType());
        if (newSettings.getFavoritesSpeedMs() != null && newSettings.getFavoritesSpeedMs() >= 500) current.setFavoritesSpeedMs(newSettings.getFavoritesSpeedMs());
        if (newSettings.getFavoritesTransitionMs() != null && newSettings.getFavoritesTransitionMs() >= 0) current.setFavoritesTransitionMs(newSettings.getFavoritesTransitionMs());
        if (newSettings.getFavoritesCenterSize() != null && newSettings.getFavoritesCenterSize() >= 20) current.setFavoritesCenterSize(newSettings.getFavoritesCenterSize());
        if (newSettings.getFavoritesSideSize() != null && newSettings.getFavoritesSideSize() >= 10) current.setFavoritesSideSize(newSettings.getFavoritesSideSize());
        if (newSettings.getFavoritesGap() != null && newSettings.getFavoritesGap() >= 0) current.setFavoritesGap(newSettings.getFavoritesGap());
        if (newSettings.getFavoritesAutoScroll() != null) current.setFavoritesAutoScroll(newSettings.getFavoritesAutoScroll());
        if (newSettings.getFavoritesDirection() != null) current.setFavoritesDirection(newSettings.getFavoritesDirection());
        if (newSettings.getFavoritesVisibleCount() != null && newSettings.getFavoritesVisibleCount() >= 2) current.setFavoritesVisibleCount(newSettings.getFavoritesVisibleCount());
        if (newSettings.getFavoritesEnabled() != null) current.setFavoritesEnabled(newSettings.getFavoritesEnabled());
        if (newSettings.getFavoritesTitle() != null) current.setFavoritesTitle(newSettings.getFavoritesTitle());
        if (newSettings.getFeaturedProductIds() != null) {
            if (current.getFeaturedProductIds() == null) {
                current.setFeaturedProductIds(new java.util.ArrayList<>());
            }
            current.getFeaturedProductIds().clear();
            current.getFeaturedProductIds().addAll(newSettings.getFeaturedProductIds());
        }

        // Bannières Promotions & Collections
        if (newSettings.getPromoBannerUrl() != null) current.setPromoBannerUrl(newSettings.getPromoBannerUrl());
        if (newSettings.getPromoBannerVideoUrl() != null) current.setPromoBannerVideoUrl(newSettings.getPromoBannerVideoUrl());
        if (newSettings.getDefaultCollectionBannerUrl() != null) current.setDefaultCollectionBannerUrl(newSettings.getDefaultCollectionBannerUrl());
        if (newSettings.getCollectionBannerVideoUrl() != null) current.setCollectionBannerVideoUrl(newSettings.getCollectionBannerVideoUrl());
        if (newSettings.getCollectionsBannerImage() != null) current.setCollectionsBannerImage(newSettings.getCollectionsBannerImage());
        if (newSettings.getCollectionsBannerTitle() != null) current.setCollectionsBannerTitle(newSettings.getCollectionsBannerTitle());
        if (newSettings.getCollectionsBannerDesc() != null) current.setCollectionsBannerDesc(newSettings.getCollectionsBannerDesc());
        if (newSettings.getCollectionsBannerEnabled() != null) current.setCollectionsBannerEnabled(newSettings.getCollectionsBannerEnabled());

        if (newSettings.getBentoPoultryImageUrl() != null) current.setBentoPoultryImageUrl(newSettings.getBentoPoultryImageUrl());
        if (newSettings.getBentoIncubatorImageUrl() != null) current.setBentoIncubatorImageUrl(newSettings.getBentoIncubatorImageUrl());
        if (newSettings.getBentoFeedImageUrl() != null) current.setBentoFeedImageUrl(newSettings.getBentoFeedImageUrl());
        if (newSettings.getBentoHealthImageUrl() != null) current.setBentoHealthImageUrl(newSettings.getBentoHealthImageUrl());

        return appSettingRepository.save(current);
    }
}
