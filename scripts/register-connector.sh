#!/bin/bash

# Wait for Kafka Connect to be ready
echo "Waiting for Kafka Connect to be ready..."
while ! curl -s http://localhost:8083/connectors > /dev/null 2>&1; do
    sleep 2
done
echo "Kafka Connect is ready!"

# Register MySQL Source Connector
echo "Registering MySQL Source Connector..."
curl -X POST http://localhost:8083/connectors \
  -H "Content-Type: application/json" \
  -d @connectors/mysql-source-connector.json

echo ""
echo "Connector registered!"

# Check connector status
echo "Checking connector status..."
sleep 3
curl -s http://localhost:8083/connectors/mysql-source-connector/status | jq .
