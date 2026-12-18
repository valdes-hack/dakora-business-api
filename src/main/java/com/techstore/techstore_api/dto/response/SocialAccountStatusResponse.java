package com.techstore.techstore_api.dto.response;

import lombok.Builder;
import lombok.Data;

import java.util.List;

/**
 * État d'une plateforme sociale côté administration :
 * ce qu'elle permet réellement, si elle est connectée et ce qu'il manque.
 */
@Data
@Builder
public class SocialAccountStatusResponse {
    private String platform;              // FACEBOOK, INSTAGRAM, TIKTOK, WHATSAPP_STATUS, MESSENGER
    private String label;
    private boolean autoPublish;          // publication automatique possible via API officielle
    private boolean connected;            // un compte social est enregistré pour cette plateforme
    private String accountName;           // nom du compte connecté
    private boolean configReady;           // identifiants applicatifs présents côté backend
    private List<String> missingConfig;   // variables d'environnement à renseigner
    private String capability;            // texte honnête de ce que la plateforme autorise
    private String statusMessage;        // dernier résultat de test de connexion
    private List<String> missingPermissions; // autorisations manquantes détectées
    private String lastCheckedAt;        // date du dernier test de connexion
}
