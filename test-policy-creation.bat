@echo off
REM Test script for creating a policy in the policy-service
REM This demonstrates the complete workflow: Create Offer -> Create Policy

echo === Policy Service Test Script ===
echo.

REM Step 1: Create an Offer first (required before creating a policy)
echo Step 1: Creating an offer...
curl -s -X POST http://localhost:8084/offers ^
  -H "Content-Type: application/json" ^
  -d "{\"productCode\":\"TRI\",\"policyFrom\":\"2026-02-01\",\"policyTo\":\"2027-02-01\",\"selectedCovers\":[\"C1\",\"C2\"],\"answers\":[{\"type\":\"numeric\",\"questionCode\":\"NUM_OF_ADULTS\",\"answer\":\"2\"},{\"type\":\"numeric\",\"questionCode\":\"NUM_OF_CHILDREN\",\"answer\":\"1\"},{\"type\":\"choice\",\"questionCode\":\"DESTINATION\",\"answer\":\"EUR\"}]}" > offer_response.json

echo Offer Response:
type offer_response.json
echo.

REM Extract offer number from response using PowerShell
for /f "delims=" %%i in ('powershell -Command "(Get-Content offer_response.json | ConvertFrom-Json).offerNumber"') do set OFFER_NUMBER=%%i

if "%OFFER_NUMBER%"=="" (
    echo ERROR: Failed to create offer or extract offer number
    echo Response was:
    type offer_response.json
    del offer_response.json
    exit /b 1
)

echo Offer created successfully with number: %OFFER_NUMBER%
echo.

REM Step 2: Create Policy from the Offer
echo Step 2: Creating policy from offer %OFFER_NUMBER%...
curl -s -X POST http://localhost:8084/policies ^
  -H "Content-Type: application/json" ^
  -d "{\"offerNumber\":\"%OFFER_NUMBER%\",\"policyHolder\":{\"firstName\":\"John\",\"lastName\":\"Doe\",\"taxId\":\"123456789\"},\"agentLogin\":\"test-agent\"}" > policy_response.json

echo Policy Response:
type policy_response.json
echo.

REM Extract policy number from response using PowerShell
for /f "delims=" %%i in ('powershell -Command "(Get-Content policy_response.json | ConvertFrom-Json).policyNumber"') do set POLICY_NUMBER=%%i

if "%POLICY_NUMBER%"=="" (
    echo ERROR: Failed to create policy or extract policy number
    echo Response was:
    type policy_response.json
    del offer_response.json
    del policy_response.json
    exit /b 1
)

echo Policy created successfully with number: %POLICY_NUMBER%
echo.

REM Step 3: Retrieve the created policy
echo Step 3: Retrieving policy %POLICY_NUMBER%...
curl -s http://localhost:8084/policies/%POLICY_NUMBER% > get_policy_response.json

echo Get Policy Response:
type get_policy_response.json
echo.

REM Cleanup temp files
del offer_response.json
del policy_response.json
del get_policy_response.json

echo === Test Complete ===
pause

@REM Made with Bob
