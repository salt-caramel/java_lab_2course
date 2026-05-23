package ru.tkachenko.dataaccess.entities.details;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import ru.tkachenko.mapper.MyMappingException;

import java.util.HashMap;
import java.util.HashSet;

@Converter
public class SupportedModelsConverter implements AttributeConverter<HashMap<String, HashSet<String>>, String> {
    private static final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public String convertToDatabaseColumn(HashMap<String, HashSet<String>> stringHashSetHashMap) {
        try {
            return objectMapper.writeValueAsString(stringHashSetHashMap);
        } catch (JsonProcessingException e) {
            throw new MyMappingException(e.getMessage());
        }
    }

    @Override
    public HashMap<String, HashSet<String>> convertToEntityAttribute(String json) {
        try {
            return objectMapper.readValue(json, new TypeReference<HashMap<String, HashSet<String>>>() {});
        } catch (JsonProcessingException e) {
            throw new MyMappingException(e.getMessage());
        }
    }
}
