package com.techstore.techstore_api.dto.response;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Vue d'une opération de publication (live ou historique) avec le résultat
 * détaillé de chaque plateforme visée.
 */
@Data
@Builder
public class SocialPostResponse {
    private Long id;
    private LocalDateTime createdAt;
    private String description;
    private String hashtags;
    private String callToAction;
    private List<Long> productIds;
    private List<String> platforms;
    private List<ResultView> results;

    @Data
    @Builder
    public static class ResultView {
        private String platform;
        private String status;      // PUBLISHED | FAILED | NOT_SUPPORTED
        private String postUrl;
        private String message;
    }
}
