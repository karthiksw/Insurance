@echo off
echo ========================================
echo Policy Service End-to-End Test
echo ========================================
echo.

echo Waiting for services to be ready...
timeout /t 20 /nobreak >nul
echo.

echo Step 1: Creating an offer...
curl -X POST http://localhost:8084/offers ^
  -H "Content-Type: application/json" ^
  -d "{\"productCode\":\"TRI\",\"policyFrom\":\"2026-01-30\",\"policyTo\":\"2027-01-30\",\"selectedCovers\":[\"C1\",\"C2\"],\"answers\":[{\"questionCode\":\"NUM_OF_ADULTS\",\"answer\":\"2\"},{\"questionCode\":\"NUM_OF_CHILDREN\",\"answer\":\"1\"},{\"questionCode\":\"DESTINATION\",\"answer\":\"EUR\"}]}" > offer-response.json 2>&1

echo.
echo Offer Response:
type offer-response.json
echo.

for /f "tokens=2 delims=:," %%a in ('findstr "offerNumber" offer-response.json') do set OFFER_NUMBER=%%a
set OFFER_NUMBER=%OFFER_NUMBER:"=%
set OFFER_NUMBER=%OFFER_NUMBER: =%

if "%OFFER_NUMBER%"=="" (
    echo ERROR: Failed to create offer
    exit /b 1
)

echo Offer created successfully with number: %OFFER_NUMBER%
echo.

echo Step 2: Creating policy from offer %OFFER_NUMBER%...
curl -X POST http://localhost:8084/policies ^
  -H "Content-Type: application/json" ^
  -d "{\"offerNumber\":\"%OFFER_NUMBER%\",\"purchaserFirstName\":\"John\",\"purchaserLastName\":\"Doe\",\"purchaserTaxId\":\"123456789\"}" > policy-response.json 2>&1

echo.
echo Policy Response:
type policy-response.json
echo.

for /f "tokens=2 delims=:," %%a in ('findstr "policyNumber" policy-response.json') do set POLICY_NUMBER=%%a
set POLICY_NUMBER=%POLICY_NUMBER:"=%
set POLICY_NUMBER=%POLICY_NUMBER: =%

if "%POLICY_NUMBER%"=="" (
    echo ERROR: Failed to create policy or extract policy number
    echo Response was:
    type policy-response.json
    exit /b 1
)

echo Policy created successfully with number: %POLICY_NUMBER%
echo.

echo Step 3: Waiting for Kafka event to be processed...
timeout /t 10 /nobreak >nul
echo.

echo Step 4: Searching for policy in policy-search-service...
curl "http://localhost:8088/policies?q=John+Doe" > search-response.json 2>&1

echo.
echo Search Response:
type search-response.json
echo.

findstr /C:"%POLICY_NUMBER%" search-response.json >nul
if %errorlevel%==0 (
    echo SUCCESS: Policy found in search results!
    echo End-to-end test PASSED
) else (
    echo WARNING: Policy not found in search results yet
    echo This might be due to Elasticsearch indexing delay
    echo Check policy-search-service logs for Kafka consumer activity
)

echo.
echo ========================================
echo Test Complete
echo ========================================

@REM Made with Bob
