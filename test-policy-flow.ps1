# Test End-to-End Policy Flow
Write-Host "=== Testing End-to-End Policy Flow ===" -ForegroundColor Cyan

# Step 1: Authenticate
Write-Host ""
Write-Host "1. Authenticating..." -ForegroundColor Yellow
$authResponse = Invoke-RestMethod -Uri "http://localhost:8083/auth/login" -Method POST -ContentType "application/json" -Body '{"username":"jimmy.solid","password":"secret"}'

$token = $authResponse.accessToken
Write-Host "   Token obtained: $($token.Substring(0,50))..." -ForegroundColor Green

# Step 2: Create Offer
Write-Host ""
Write-Host "2. Creating offer..." -ForegroundColor Yellow
$offerData = @{
    productCode = "TRI"
    policyFrom = "2024-01-01"
    policyTo = "2024-12-31"
    selectedCovers = @("C1", "C2")
    answers = @(
        @{ 
            type = "numeric"
            questionCode = "NUM_OF_ADULTS"
            answer = "2"
        }
        @{ 
            type = "numeric"
            questionCode = "NUM_OF_CHILDREN"
            answer = "1"
        }
        @{ 
            type = "choice"
            questionCode = "DESTINATION"
            answer = "EUR"
        }
    )
} | ConvertTo-Json -Depth 10

$offerResponse = Invoke-RestMethod -Uri "http://localhost:8084/offers" -Method POST -Headers @{ "Authorization" = "Bearer $token" } -ContentType "application/json" -Body $offerData

$offerNumber = $offerResponse.offerNumber
Write-Host "   Offer created: $offerNumber" -ForegroundColor Green
Write-Host "   Total Price: $($offerResponse.totalPrice)" -ForegroundColor Green

# Step 3: Create Policy from Offer
Write-Host ""
Write-Host "3. Creating policy from offer..." -ForegroundColor Yellow
$policyData = @{
    offerNumber = $offerNumber
    policyHolder = @{
        firstName = "John"
        lastName = "Doe"
        taxId = "123456789"
    }
    agentLogin = "jimmy.solid"
} | ConvertTo-Json

$policyResponse = Invoke-RestMethod -Uri "http://localhost:8084/policies" -Method POST -Headers @{ "Authorization" = "Bearer $token" } -ContentType "application/json" -Body $policyData

$policyNumber = $policyResponse.policyNumber
Write-Host "   Policy created: $policyNumber" -ForegroundColor Green

# Step 4: Wait for Kafka processing
Write-Host ""
Write-Host "4. Waiting for Kafka event processing..." -ForegroundColor Yellow
Start-Sleep -Seconds 3

# Step 5: Search for policy in Elasticsearch
Write-Host ""
Write-Host "5. Searching for policy in Elasticsearch..." -ForegroundColor Yellow
try {
    $searchResponse = Invoke-RestMethod -Uri "http://localhost:8088/policies?q=$policyNumber" -Method GET -Headers @{ "Authorization" = "Bearer $token" }
    
    if ($searchResponse.policies -and $searchResponse.policies.Count -gt 0) {
        Write-Host "   Success - Policy found in search!" -ForegroundColor Green
        Write-Host "   Policy Number: $($searchResponse.policies[0].number)" -ForegroundColor Green
        Write-Host "   Product: $($searchResponse.policies[0].product)" -ForegroundColor Green
        Write-Host "   Policy Holder: $($searchResponse.policies[0].policyHolder)" -ForegroundColor Green
    } else {
        Write-Host "   Failed - Policy not found in search" -ForegroundColor Red
    }
} catch {
    Write-Host "   Failed - Search error: $_" -ForegroundColor Red
}

Write-Host ""
Write-Host "=== Test Complete ===" -ForegroundColor Cyan

# Made with Bob
