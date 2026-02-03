#!/bin/bash

echo "=== Kafka Connect Status ==="
curl -s http://localhost:8083/ | jq .

echo ""
echo "=== Registered Connectors ==="
curl -s http://localhost:8083/connectors | jq .

echo ""
echo "=== Connector Details ==="
for connector in $(curl -s http://localhost:8083/connectors | jq -r '.[]'); do
    echo "--- $connector ---"
    curl -s http://localhost:8083/connectors/$connector/status | jq .
done

echo ""
echo "=== Kafka Topics ==="
docker exec kafka kafka-topics --bootstrap-server localhost:9092 --list
