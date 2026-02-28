#!/bin/bash

# Test script for creating a policy in the policy-service
# This demonstrates the complete workflow: Create Offer -> Create Policy

echo "=== Policy Service Test Script ==="
echo ""

# Step 1: Create an Offer first (required before creating a policy)
echo "Step 1: Creating an offer..."
OFFER_RESPONSE=$(curl -s -X POST http://localhost:8084/offers \
  -H "Content-Type: application/json" \
  -d '{
    "productCode": "TRI",
    "policyFrom": "2026-02-01",
    "policyTo": "2027-02-01",
    "selectedCovers": ["C1", "C2"],
    "answers": [
      {
        "questionCode": "NUM_OF_CLAIMS",
        "answer": "0"
      },
      {
        "questionCode": "REGISTRATION_NUMBER", 
        "answer": "ABC123"
      }
    ]
  }')

echo "Offer Response: $OFFER_RESPONSE"
echo ""

# Extract offer number from response (assuming JSON response with offerNumber field)
OFFER_NUMBER=$(echo $OFFER_RESPONSE | grep -o '"offerNumber":"[^"]*"' | cut -d'"' -f4)

if [ -z "$OFFER_NUMBER" ]; then
    echo "ERROR: Failed to create offer or extract offer number"
    echo "Response was: $OFFER_RESPONSE"
    exit 1
fi

echo "Offer created successfully with number: $OFFER_NUMBER"
echo ""

# Step 2: Create Policy from the Offer
echo "Step 2: Creating policy from offer $OFFER_NUMBER..."
POLICY_RESPONSE=$(curl -s -X POST http://localhost:8084/policies \
  -H "Content-Type: application/json" \
  -d "{
    \"offerNumber\": \"$OFFER_NUMBER\",
    \"policyHolder\": {
      \"firstName\": \"John\",
      \"lastName\": \"Doe\",
      \"taxId\": \"123456789\"
    },
    \"agentLogin\": \"test-agent\"
  }")

echo "Policy Response: $POLICY_RESPONSE"
echo ""

# Extract policy number from response
POLICY_NUMBER=$(echo $POLICY_RESPONSE | grep -o '"policyNumber":"[^"]*"' | cut -d'"' -f4)

if [ -z "$POLICY_NUMBER" ]; then
    echo "ERROR: Failed to create policy or extract policy number"
    echo "Response was: $POLICY_RESPONSE"
    exit 1
fi

echo "Policy created successfully with number: $POLICY_NUMBER"
echo ""

# Step 3: Retrieve the created policy
echo "Step 3: Retrieving policy $POLICY_NUMBER..."
GET_RESPONSE=$(curl -s http://localhost:8084/policies/$POLICY_NUMBER)

echo "Get Policy Response: $GET_RESPONSE"
echo ""

echo "=== Test Complete ==="

# Made with Bob
