package com.techstore.techstore_api.controller;

import com.techstore.techstore_api.service.SocialPublishService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Point de retour public OAuth de Meta : le navigateur de l'administrateur
 * y est redirigé après consentement sur facebook.com. Le backend échange le
 * code contre des jetons de Page et les stocke chiffrés.
 */
@RestController
@RequestMapping("/api/v1/social/oauth")
@RequiredArgsConstructor
public class SocialOAuthController {

    private final SocialPublishService socialPublishService;

    @GetMapping(value = "/meta/callback", produces = MediaType.TEXT_HTML_VALUE)
    public ResponseEntity<String> metaCallback(@RequestParam(value = "code", required = false) String code,
                                               @RequestParam(value = "error_message", required = false) String errorMessage) {
        if (code == null || code.isBlank()) {
            return ResponseEntity.ok(html("Connexion refusée",
                    errorMessage != null ? errorMessage : "Aucun code d'autorisation reçu depuis Meta."));
        }
        try {
            String summary = socialPublishService.completeMetaOAuth(code);
            return ResponseEntity.ok(html("Comptes sociaux connectés", summary));
        } catch (Exception e) {
            return ResponseEntity.ok(html("Échec de la connexion", e.getMessage() != null ? e.getMessage() : "Erreur inconnue."));
        }
    }

    private String html(String title, String body) {
        return "<!doctype html><html lang=\"fr\"><head><meta charset=\"utf-8\">"
                + "<title>DAKORA BUSINESS — " + title + "</title>"
                + "<style>body{font-family:system-ui,sans-serif;background:#0f121d;color:#e2e8f0;display:flex;align-items:center;justify-content:center;height:100vh;margin:0}"
                + ".card{max-width:520px;padding:32px;border-radius:24px;border:1px solid #6366f155;background:#161926}"
                + "h1{color:#818cf8;font-size:20px;margin:0 0 12px}p{font-size:14px;line-height:1.5;color:#94a3b8}</style></head>"
                + "<body><div class=\"card\"><h1>" + title + "</h1><p>" + body + "</p>"
                + "<p style=\"font-size:12px;color:#64748b\">Vous pouvez fermer cet onglet et retourner à l'administration DAKORA BUSINESS.</p>"
                + "</div></body></html>";
    }
}
