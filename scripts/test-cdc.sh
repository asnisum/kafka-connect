#!/bin/bash

echo "=== Testing CDC Pipeline ==="

# Insert new user
echo "1. Inserting new user..."
docker exec mysql mysql -utestuser -ptestpassword testdb -e "INSERT INTO users (name, email) VALUES ('David', 'david@example.com');"

sleep 2

# Update user
echo "2. Updating user..."
docker exec mysql mysql -utestuser -ptestpassword testdb -e "UPDATE users SET name = 'David Updated' WHERE email = 'david@example.com';"

sleep 2

# Insert new product
echo "3. Inserting new product..."
docker exec mysql mysql -utestuser -ptestpassword testdb -e "INSERT INTO products (name, price, stock) VALUES ('Monitor', 350.00, 30);"

sleep 2

# Check Elasticsearch
echo "4. Checking Elasticsearch users index..."
curl -s http://localhost:9200/users/_search?pretty | head -50

echo ""
echo "5. Checking Elasticsearch products index..."
curl -s http://localhost:9200/products/_search?pretty | head -50

echo ""
echo "=== CDC Test Complete ==="
