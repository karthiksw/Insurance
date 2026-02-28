# Policy creation test: create offer, then create policy with that offer number
$ErrorActionPreference = 'Stop'

Write-Host "=== Policy Service Test (Offer -> Policy) ===" -ForegroundColor Cyan
Write-Host ""

# Step 1: Create offer
Write-Host "Step 1: Creating offer..."
$offerBody = @{
    productCode   = "TRI"
    policyFrom    = "2026-02-01"
    policyTo      = "2027-02-01"
    selectedCovers = @("C1", "C2")
    answers       = @(
        @{ type = "numeric"; questionCode = "NUM_OF_ADULTS"; answer = "2" },
        @{ type = "numeric"; questionCode = "NUM_OF_CHILDREN"; answer = "1" },
        @{ type = "choice"; questionCode = "DESTINATION"; answer = "EUR" }
    )
} | ConvertTo-Json -Depth 5

try {
    $offerResponse = Invoke-RestMethod -Uri "http://localhost:8084/offers" -Method Post -ContentType "application/json" -Body $offerBody
} catch {
    Write-Host "Offer request failed: $($_.Exception.Message)" -ForegroundColor Red
    if ($_.Exception.Response) {
        $reader = New-Object System.IO.StreamReader($_.Exception.Response.GetResponseStream())
        $reader.BaseStream.Position = 0
        Write-Host $reader.ReadToEnd()
    }
    exit 1
}

$offerNumber = $offerResponse.offerNumber
if (-not $offerNumber) {
    Write-Host "ERROR: No offerNumber in response. Response: $($offerResponse | ConvertTo-Json)" -ForegroundColor Red
    exit 1
}
Write-Host "Offer created: $offerNumber" -ForegroundColor Green
Write-Host ""

# Step 2: Create policy from offer
Write-Host "Step 2: Creating policy from offer $offerNumber..."
$policyBody = @{
    offerNumber   = $offerNumber
    policyHolder  = @{ firstName = "John"; lastName = "Doe"; taxId = "123456789" }
    agentLogin    = "test-agent"
} | ConvertTo-Json

try {
    $policyResponse = Invoke-RestMethod -Uri "http://localhost:8084/policies" -Method Post -ContentType "application/json" -Body $policyBody
} catch {
    Write-Host "Policy request failed: $($_.Exception.Message)" -ForegroundColor Red
    if ($_.Exception.Response) {
        $reader = New-Object System.IO.StreamReader($_.Exception.Response.GetResponseStream())
        $reader.BaseStream.Position = 0
        Write-Host $reader.ReadToEnd()
    }
    exit 1
}

$policyNumber = $policyResponse.policyNumber
if (-not $policyNumber) {
    Write-Host "ERROR: No policyNumber in response. Response: $($policyResponse | ConvertTo-Json)" -ForegroundColor Red
    exit 1
}
Write-Host "Policy created: $policyNumber" -ForegroundColor Green
Write-Host ""

# Step 3: Get policy
Write-Host "Step 3: Getting policy $policyNumber..."
try {
    $getPolicy = Invoke-RestMethod -Uri "http://localhost:8084/policies/$policyNumber" -Method Get
    Write-Host ($getPolicy | ConvertTo-Json -Depth 5)
} catch {
    Write-Host "Get policy failed: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host ""
Write-Host "=== Test Complete ===" -ForegroundColor Cyan
