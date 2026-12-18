package com.techstore.techstore_api.dto.request;

import lombok.Data;

import java.util.List;

@Data
public class SocialPublishRequest {
    private List<Long> productIds;
    private List<String> platforms;   // noms de SocialPlatform
    private String description;
    private String hashtags;
    private String callToAction;
}
