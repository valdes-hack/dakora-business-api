package com.techstore.techstore_api.dto.response;

import lombok.Builder;
import lombok.Data;

import java.util.List;

/** Résultat d'un test de connexion sociale demandé par l'administrateur. */
@Data
@Builder
public class SocialConnectionTestResponse {
    private String platform;
    private boolean ok;
    private String message;
    private List<String> missingPermissions;
}
