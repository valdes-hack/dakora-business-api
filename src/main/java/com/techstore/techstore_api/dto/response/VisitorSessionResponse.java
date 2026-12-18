package com.techstore.techstore_api.dto.response;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * Vue administrateur d'une session visiteur active :
 * permet à l'administration de savoir qui accède au site,
 * depuis quel appareil et quelle page, sans données personnelles sensibles.
 */
@Data
@Builder
public class VisitorSessionResponse {
    private Long id;
    private String sessionId;
    private String type;            // ANONYMOUS | AUTHENTICATED | ADMIN
    private Long userId;           // renseigné si le visiteur est connecté
    private boolean firstVisit;
    private Integer pageViews;
    private String lastPageUrl;
    private String trafficSource;
    private String userAgent;
    private String ipAnonymized;    // dernier octet masqué
    private LocalDateTime createdAt;
    private LocalDateTime lastActivityAt;
    private LocalDateTime expiresAt;
}
