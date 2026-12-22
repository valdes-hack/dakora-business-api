package com.techstore.techstore_api.util;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.techstore.techstore_api.model.SocialPlatform;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import java.util.ArrayList;
import java.util.List;

@Converter
public class SocialPlatformListConverter implements AttributeConverter<List<SocialPlatform>, String> {

    private static final ObjectMapper mapper = new ObjectMapper();

    @Override
    public String convertToDatabaseColumn(List<SocialPlatform> list) {
        if (list == null) {
            return "[]";
        }
        try {
            return mapper.writeValueAsString(list);
        } catch (Exception e) {
            return "[]";
        }
    }

    @Override
    public List<SocialPlatform> convertToEntityAttribute(String dbData) {
        if (dbData == null || dbData.trim().isEmpty() || "null".equals(dbData.trim())) {
            return new ArrayList<>();
        }
        try {
            return mapper.readValue(dbData, new TypeReference<List<SocialPlatform>>() {});
        } catch (Exception e) {
            System.err.println("⚠️ SocialPlatformListConverter error on dbData: " + dbData + " - " + e.getMessage());
            return new ArrayList<>();
        }
    }
}
