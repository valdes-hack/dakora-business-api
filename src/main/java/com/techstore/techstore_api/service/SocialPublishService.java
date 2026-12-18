package com.techstore.techstore_api.service;

import com.techstore.techstore_api.dto.request.SocialPublishRequest;
import com.techstore.techstore_api.dto.response.SocialAccountStatusResponse;
import com.techstore.techstore_api.dto.response.SocialPostResponse;

import java.util.List;

public interface SocialPublishService {

    /** État honnête de chaque plateforme : capacité, connexion, configuration manquante. */
    List<SocialAccountStatusResponse> getAccountStatuses();

    /** URL d'autorisation OAuth officielle pour connecter un compte (Meta, TikTok). */
    String buildAuthorizeUrl(String platform);

    /** Termine l'échange OAuth Meta (code -> jetons -> Page + compte Instagram). */
    String completeMetaOAuth(String code) throws Exception;

    /** Exécute la publication multiréseaux et enregistre l'historique complet. */
    SocialPostResponse publish(SocialPublishRequest request);

    /** Historique filtrable par plateforme, statut et période. */
    List<SocialPostResponse> getHistory(String platform, String status, String from, String to);

    /** Relance uniquement les plateformes en échec d'une publication existante. */
    SocialPostResponse retry(Long postId);
}
