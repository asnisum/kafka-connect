package com.example.consumer.service;

import com.example.consumer.model.UserDocument;
import com.example.consumer.repository.UserRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserConsumerService {

    private final UserRepository userRepository;
    private final ObjectMapper objectMapper;

    @KafkaListener(topics = "mysql.testdb.users", groupId = "es-consumer-group")
    public void consumeUserEvent(String message) {
        try {
            log.debug("Received user event: {}", message);

            if (message == null || message.isEmpty()) {
                log.warn("Received empty message");
                return;
            }

            JsonNode root = objectMapper.readTree(message);

            // Handle delete events (tombstone)
            if (root.isNull() || root.isEmpty()) {
                log.info("Received tombstone event");
                return;
            }

            // Extract payload if schema wrapper exists, otherwise use root
            JsonNode jsonNode = root.has("payload") ? root.get("payload") : root;

            if (jsonNode.isNull()) {
                log.info("Received tombstone event (null payload)");
                return;
            }

            String operation = jsonNode.has("__op") ? jsonNode.get("__op").asText() : "c";
            String deletedStr = jsonNode.has("__deleted") ? jsonNode.get("__deleted").asText() : "false";
            boolean deleted = "true".equalsIgnoreCase(deletedStr);

            String id = jsonNode.has("id") ? jsonNode.get("id").asText() : null;
            if (id == null) {
                log.warn("No ID found in message");
                return;
            }

            if (deleted || "d".equals(operation)) {
                log.info("Deleting user with id: {}", id);
                userRepository.deleteById(id);
                return;
            }

            UserDocument userDocument = UserDocument.builder()
                    .id(id)
                    .name(jsonNode.has("name") ? jsonNode.get("name").asText() : null)
                    .email(jsonNode.has("email") ? jsonNode.get("email").asText() : null)
                    .operation(operation)
                    .sourceTimestamp(jsonNode.has("__source_ts_ms") ? jsonNode.get("__source_ts_ms").asLong() : null)
                    .deleted(false)
                    .build();

            userRepository.save(userDocument);
            log.info("Saved user to Elasticsearch: {}", userDocument);

        } catch (Exception e) {
            log.error("Error processing user event: {}", message, e);
        }
    }
}
