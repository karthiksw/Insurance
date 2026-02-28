package pl.altkom.asc.lab.micronaut.poc.policy.infrastructure.adapters.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.apache.kafka.common.errors.SerializationException;
import org.apache.kafka.common.serialization.Serializer;

import java.util.Map;

/**
 * Custom Kafka serializer that converts objects to JSON strings
 * without adding any headers, for compatibility with older Kafka brokers
 */
public class StringJsonSerializer implements Serializer<Object> {
    
    private final ObjectMapper objectMapper;
    
    public StringJsonSerializer() {
        this.objectMapper = new ObjectMapper();
        // Register module for Java 8 date/time types
        this.objectMapper.registerModule(new JavaTimeModule());
        // Write dates as strings, not timestamps
        this.objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    }

    @Override
    public void configure(Map<String, ?> configs, boolean isKey) {
        // No configuration needed
    }

    @Override
    public byte[] serialize(String topic, Object data) {
        if (data == null) {
            return null;
        }
        
        try {
            return objectMapper.writeValueAsBytes(data);
        } catch (Exception e) {
            throw new SerializationException("Error serializing object to JSON", e);
        }
    }

    @Override
    public void close() {
        // Nothing to close
    }
}

// Made with Bob
