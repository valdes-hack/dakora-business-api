package com.techstore.techstore_api.controller;

import com.techstore.techstore_api.dto.response.ApiResponse;
import com.techstore.techstore_api.model.AppSetting;
import com.techstore.techstore_api.service.AppSettingService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import org.springframework.web.multipart.MultipartFile;
import com.techstore.techstore_api.service.FileStorageService;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/v1/settings")
@RequiredArgsConstructor
public class AppSettingController {

    private final AppSettingService appSettingService;
    private final FileStorageService fileStorageService;

    @Value("${app.base-url}")
    private String baseUrl;

    // Accessible publiquement pour le Front-End (Navbar, Footer)
    @GetMapping
    public ResponseEntity<ApiResponse<AppSetting>> getSettings() {
        return ResponseEntity.ok(ApiResponse.<AppSetting>builder()
                .status("success")
                .code(200)
                .message("Paramètres de l'application récupérés")
                .data(appSettingService.getSettings())
                .timestamp(LocalDateTime.now())
                .build());
    }

    // Endpoint de debug temporaire pour diagnostiquer le problème
    @GetMapping("/debug")
    public ResponseEntity<String> debugSettings() {
        try {
            AppSetting settings = appSettingService.getSettings();
            return ResponseEntity.ok("✅ Settings chargés : " + settings.getSiteName());
        } catch (Exception e) {
            return ResponseEntity.status(500).body("❌ Erreur: " + e.getClass().getName() + " - " + e.getMessage() + "\nCause: " + (e.getCause() != null ? e.getCause().getMessage() : "null"));
        }
    }

    // Accessible uniquement par l'admin
    @PutMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<AppSetting>> updateSettings(@RequestBody AppSetting settings) {
        return ResponseEntity.ok(ApiResponse.<AppSetting>builder()
                .status("success")
                .code(200)
                .message("Paramètres mis à jour avec succès")
                .data(appSettingService.updateSettings(settings))
                .timestamp(LocalDateTime.now())
                .build());
    }
    // Upload d'une image Hero (Ancienne méthode, gardée pour rétrocompatibilité si besoin)
    @PostMapping(value = "/hero-image", consumes = "multipart/form-data")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<AppSetting>> uploadHeroImage(@RequestParam("file") MultipartFile file) {
        String url = fileStorageService.storeFile(file);
        
        AppSetting settings = appSettingService.getSettings();
        // Si l'URL est déjà complète (Cloudinary), l'utiliser telle quelle
        // Sinon, ajouter le préfixe local
        String fullUrl = url.startsWith("http") ? url : baseUrl + "/uploads/products/" + url;
        settings.setHeroImageUrl(fullUrl);
        
        return ResponseEntity.ok(ApiResponse.<AppSetting>builder()
                .status("success")
                .code(200)
                .message("Image d'accueil mise à jour")
                .data(appSettingService.updateSettings(settings))
                .timestamp(LocalDateTime.now())
                .build());
    }

    // Upload générique d'un média (Image ou Vidéo)
    @PostMapping(value = "/upload-media", consumes = "multipart/form-data")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<String>> uploadMedia(@RequestParam("file") MultipartFile file) {
        try {
            String url = fileStorageService.storeFile(file);
            String fullUrl = url.startsWith("http") ? url : baseUrl + "/uploads/products/" + url;
            return ResponseEntity.ok(ApiResponse.<String>builder()
                    .status("success").code(200)
                    .message("Média uploadé avec succès")
                    .data(fullUrl)
                    .timestamp(LocalDateTime.now())
                    .build());
        } catch (Exception e) {
            String cause = e.getCause() != null ? e.getCause().getMessage() : e.getMessage();
            return ResponseEntity.status(500).body(ApiResponse.<String>builder()
                    .status("error").code(500)
                    .message("Erreur upload : " + (cause != null ? cause : e.toString()))
                    .timestamp(LocalDateTime.now())
                    .build());
        }
    }
}
