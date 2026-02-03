package com.example.consumer.service;

import com.example.consumer.model.ProductDocument;
import com.example.consumer.repository.ProductRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProductConsumerService {

    private final ProductRepository productRepository;
    private final ObjectMapper objectMapper;

    @KafkaListener(topics = "mysql.testdb.products", groupId = "es-consumer-group")
    public void consumeProductEvent(String message) {
        try {
            log.debug("Received product event: {}", message);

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
                log.info("Deleting product with id: {}", id);
                productRepository.deleteById(id);
                return;
            }

            ProductDocument productDocument = ProductDocument.builder()
                    .id(id)
                    .name(jsonNode.has("name") ? jsonNode.get("name").asText() : null)
                    .price(jsonNode.has("price") ? new BigDecimal(jsonNode.get("price").asText()) : null)
                    .stock(jsonNode.has("stock") ? jsonNode.get("stock").asInt() : null)
                    .operation(operation)
                    .sourceTimestamp(jsonNode.has("__source_ts_ms") ? jsonNode.get("__source_ts_ms").asLong() : null)
                    .deleted(false)
                    .build();

            productRepository.save(productDocument);
            log.info("Saved product to Elasticsearch: {}", productDocument);

        } catch (Exception e) {
            log.error("Error processing product event: {}", message, e);
        }
    }
}
