package com.enactor.bus.util;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * Helper class for JSON serialization and deserialization using Jackson.
 * Provides utility methods to convert Java objects to JSON strings and vice versa.
 */
public class JsonUtil {
    private static final ObjectMapper mapper = new ObjectMapper();

    /**
     * Converts the given object to its JSON string representation.
     *
     * @param obj the object to be converted to JSON
     * @return the JSON string representation of the object
     * @throws RuntimeException if the conversion fails
     */
    public static String toJson(Object obj) {
        try {
            return mapper.writeValueAsString(obj);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to convert object to JSON", e);
        }
    }

    /**
     * Deserializes the given JSON string into an object of the specified type.
     *
     * @param json the JSON string to deserialize
     * @param type the class of the object to deserialize into
     * @param <T>  the type of the object to return
     * @return an instance of the specified type populated with data from the JSON string
     * @throws RuntimeException if the JSON cannot be parsed into the specified type
     */
    public static <T> T fromJson(String json, Class<T> type) {
        try {
            return mapper.readValue(json, type);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to parse JSON", e);
        }
    }
}