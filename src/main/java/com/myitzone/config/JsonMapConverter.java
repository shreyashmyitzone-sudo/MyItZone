package com.myitzone.config;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import java.util.Map;

@Converter
public class JsonMapConverter implements AttributeConverter<
        Map<String, Map<String, Map<String, Boolean>>>, String> {

    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    public String convertToDatabaseColumn(Map<String, Map<String, Map<String, Boolean>>> attribute) {
        try {
            return attribute != null ? mapper.writeValueAsString(attribute) : null;
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Could not convert map to JSON", e);
        }
    }

    @Override
    public Map<String, Map<String, Map<String, Boolean>>> convertToEntityAttribute(String dbData) {
        try {
            if (dbData == null) return null;

            return mapper.readValue(dbData, new TypeReference<Map<String, Map<String, Map<String, Boolean>>>>() {});
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Could not convert JSON to map", e);
        }
    }
}