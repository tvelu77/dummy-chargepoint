package fr.uge.dummychargepoint.utils;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.Objects;

public class JsonParser {

  public static <T> String objectToJsonString(T object) {
    Objects.requireNonNull(object);
    var mapper = new ObjectMapper();
    try {
      return mapper.writeValueAsString(object);
    } catch (JsonProcessingException e) {
      throw new IllegalArgumentException("Unable to parse object to JSON string : " + e);
    }
  }

  public static <T> T stringToObject(Class<T> type, String content) {
    Objects.requireNonNull(type);
    Objects.requireNonNull(content);
    var mapper = new ObjectMapper();
    try {
      return mapper.readValue(content, type);
    } catch (JsonProcessingException e) {
      throw new IllegalArgumentException("Unable to parse JSON string to object : " + e);
    }
  }
}
