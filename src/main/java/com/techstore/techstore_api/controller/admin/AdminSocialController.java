package com.techstore.techstore_api.controller.admin;

import com.techstore.techstore_api.dto.request.SocialAccountConfigRequest;
import com.techstore.techstore_api.dto.request.SocialPublishRequest;
import com.techstore.techstore_api.dto.response.ApiResponse;
import com.techstore.techstore_api.dto.response.SocialAccountStatusResponse;
import com.techstore.techstore_api.dto.response.SocialPostResponse;
import com.techstore.techstore_api.service.SocialPublishService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Centre de publication multiréseaux de l'administration :
 * état des plateformes, connexion des comptes, publication et historique.
 */
@RestController
@RequestMapping("/api/v1/admin/social")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminSocialController {

    private final SocialPublishService socialPublishService;

    /** État honnête de chaque plateforme (capacité API, connexion, config manquante). */
    @GetMapping("/accounts")
    public ResponseEntity<ApiResponse<List<SocialAccountStatusResponse>>> accounts() {
        return ResponseEntity.ok(ApiResponse.<List<SocialAccountStatusResponse>>builder()
                .status("success")
                .data(socialPublishService.getAccountStatuses())
                .message("État des plateformes sociales")
                .build());
    }

    /** Configure simplement un réseau social via numéro, email ou nom d'utilisateur. */
    @PostMapping("/configure/{platform}")
    public ResponseEntity<ApiResponse<SocialAccountStatusResponse>> configure(
            @PathVariable String platform,
            @RequestBody SocialAccountConfigRequest request) {
        return ResponseEntity.ok(ApiResponse.<SocialAccountStatusResponse>builder()
                .status("success")
                .data(socialPublishService.configureAccount(platform, request != null ? request.getIdentifier() : null))
                .message("Compte " + platform + " configuré")
                .build());
    }

    /** URL d'autorisation officielle pour connecter un compte (Meta, TikTok). */
    @GetMapping("/authorize/{platform}")
    public ResponseEntity<ApiResponse<Map<String, String>>> authorize(@PathVariable String platform) {
        return ResponseEntity.ok(ApiResponse.<Map<String, String>>builder()
                .status("success")
                .data(Map.of("url", socialPublishService.buildAuthorizeUrl(platform)))
                .message("URL d'autorisation générée")
                .build());
    }

    /** Exécute la publication multiréseaux et renvoie le résultat détaillé par plateforme. */
    @PostMapping("/publish")
    public ResponseEntity<ApiResponse<SocialPostResponse>> publish(@RequestBody SocialPublishRequest request) {
        return ResponseEntity.ok(ApiResponse.<SocialPostResponse>builder()
                .status("success")
                .message("Publication traitée")
                .data(socialPublishService.publish(request))
                .build());
    }

    /** Historique filtrable : ?platform=INSTAGRAM&status=FAILED&from=2026-12-01&to=2026-12-31 */
    @GetMapping("/history")
    public ResponseEntity<ApiResponse<List<SocialPostResponse>>> history(
            @RequestParam(required = false) String platform,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String from,
            @RequestParam(required = false) String to) {
        return ResponseEntity.ok(ApiResponse.<List<SocialPostResponse>>builder()
                .status("success")
                .data(socialPublishService.getHistory(platform, status, from, to))
                .message("Historique des publications")
                .build());
    }

    /** Teste réellement la connexion d'une plateforme connectée. */
    @PostMapping("/test/{platform}")
    public ResponseEntity<ApiResponse<com.techstore.techstore_api.dto.response.SocialConnectionTestResponse>> test(
            @PathVariable String platform) {
        return ResponseEntity.ok(ApiResponse.<com.techstore.techstore_api.dto.response.SocialConnectionTestResponse>builder()
                .status("success")
                .message("Test de connexion effectué")
                .data(socialPublishService.testConnection(platform))
                .build());
    }

    /** Déconnecte (supprime) le compte social enregistré pour une plateforme. */
    @DeleteMapping("/disconnect/{platform}")
    public ResponseEntity<ApiResponse<Void>> disconnect(@PathVariable String platform) {
        socialPublishService.disconnect(platform);
        return ResponseEntity.ok(ApiResponse.<Void>builder()
                .status("success")
                .message("Compte " + platform + " déconnecté")
                .build());
    }

    /** Relance les plateformes en échec d'une publication existante. */
    @PostMapping("/retry/{postId}")
    public ResponseEntity<ApiResponse<SocialPostResponse>> retry(@PathVariable Long postId) {
        return ResponseEntity.ok(ApiResponse.<SocialPostResponse>builder()
                .status("success")
                .message("Publication relancée")
                .data(socialPublishService.retry(postId))
                .build());
    }
}
