#!/bin/bash

# ClientRegionFilter Test Script
# Tests X-Client-Region header behavior according to specification

# Configuration
BASE_URL="http://localhost:8072"
# Use a routed service endpoint instead of actuator
TEST_ENDPOINT="/station/actuator/health"  # Using health endpoint that we know works
COLORS=true

# Color codes
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# Helper functions
print_header() {
    echo -e "\n${BLUE}========================================${NC}"
    echo -e "${BLUE}$1${NC}"
    echo -e "${BLUE}========================================${NC}\n"
}

print_test() {
    echo -e "${YELLOW}Test: $1${NC}"
}

print_pass() {
    echo -e "${GREEN}✓ PASS: $1${NC}"
}

print_fail() {
    echo -e "${RED}✗ FAIL: $1${NC}"
}

print_info() {
    echo -e "${BLUE}ℹ INFO: $1${NC}"
}

# Test counter
TOTAL_TESTS=0
PASSED_TESTS=0
FAILED_TESTS=0

run_test() {
    ((TOTAL_TESTS++))
    local test_name="$1"
    local curl_args="$2"
    local expected_region="$3"

    print_test "$test_name"
    print_info "Command: curl -s -i $curl_args \"${BASE_URL}${TEST_ENDPOINT}\""

    # --- FIX APPLIED HERE ---
    # We use 'eval' to correctly interpret the quoted strings inside $curl_args
    response=$(eval curl -s -i $curl_args "${BASE_URL}${TEST_ENDPOINT}")
    # ------------------------

    # Extract X-Client-Region from response headers (case-insensitive)
    actual_region=$(echo "$response" | grep -i "^X-Client-Region:" | sed -E 's/^X-Client-Region:[[:space:]]*//I' | tr -d '\r')

    # Extract HTTP status code
    status_code=$(echo "$response" | grep "^HTTP" | awk '{print $2}')

    echo "Status Code: $status_code"
    echo "Expected Region: '$expected_region'"
    echo "Actual Region: '$actual_region'"

    # Show all response headers for debugging
    if [ -z "$actual_region" ]; then
        print_info "All response headers:"
        echo "$response" | grep "^[A-Za-z-]*:" | head -10
    fi

    # Validate result
    if [ "$actual_region" == "$expected_region" ]; then
        print_pass "$test_name"
        ((PASSED_TESTS++))
    else
        print_fail "$test_name - Expected '$expected_region' but got '$actual_region'"
        ((FAILED_TESTS++))
    fi

    echo ""
}

# Main test execution
print_header "ClientRegionFilter Test Suite"

# Check available routes
print_info "Available gateway routes to test against:"
echo "  - /user/** (User Service)"
echo "  - /billing/** (Billing Service)"
echo "  - /station/** (Station Service)"
echo ""
print_info "Using endpoint: ${TEST_ENDPOINT}"
print_info "If this endpoint doesn't exist, update TEST_ENDPOINT in the script"
echo ""

# Check if gateway is running
print_info "Checking if gateway is accessible at $BASE_URL..."
if ! curl -s --max-time 5 "${BASE_URL}/actuator/health" > /dev/null 2>&1; then
    print_fail "Gateway is not accessible at $BASE_URL. Please start the gateway service first."
    exit 1
fi
print_pass "Gateway is accessible"
echo ""

# Test 1: No headers - should default to "unknown"
run_test \
    "No region headers → expect X-Client-Region: unknown" \
    "" \
    "unknown"

# Test 2: Accept-Language with single locale
run_test \
    "Accept-Language: en-US → expect X-Client-Region: en-US" \
    "-H \"Accept-Language: en-US\"" \
    "en-US"

# Test 3: Accept-Language with quality factors
run_test \
    "Accept-Language: fr-CA,fr;q=0.9 → expect X-Client-Region: fr-CA" \
    "-H \"Accept-Language: fr-CA,fr;q=0.9\"" \
    "fr-CA"

# Test 4: Accept-Language with simple language tag
run_test \
    "Accept-Language: en → expect X-Client-Region: en" \
    "-H \"Accept-Language: en\"" \
    "en"

# Test 5: Accept-Language with multiple locales
run_test \
    "Accept-Language: de-DE,de;q=0.9,en-US;q=0.8,en;q=0.7 → expect X-Client-Region: de-DE" \
    "-H \"Accept-Language: de-DE,de;q=0.9,en-US;q=0.8,en;q=0.7\"" \
    "de-DE"

# Test 6: X-Client-Region header provided
run_test \
    "X-Client-Region: ap-south-1 → expect X-Client-Region: ap-south-1" \
    "-H \"X-Client-Region: ap-south-1\"" \
    "ap-south-1"

# Test 7: X-Client-Region takes precedence over Accept-Language
run_test \
    "X-Client-Region: us-east-1 + Accept-Language: fr-CA → expect X-Client-Region: us-east-1" \
    "-H \"X-Client-Region: us-east-1\" -H \"Accept-Language: fr-CA\"" \
    "us-east-1"

# Test 8: X-Client-Region with custom value
run_test \
    "X-Client-Region: eu-west-2 → expect X-Client-Region: eu-west-2" \
    "-H \"X-Client-Region: eu-west-2\"" \
    "eu-west-2"

# Test 9: X-Client-Region with spaces (should be trimmed)
run_test \
    "X-Client-Region with spaces → expect trimmed value" \
    "-H \"X-Client-Region:  ap-northeast-1  \"" \
    "ap-northeast-1"

# Test 10: Accept-Language with only quality factor (edge case)
run_test \
    "Accept-Language: *;q=0.5 → expect X-Client-Region: *" \
    "-H \"Accept-Language: *;q=0.5\"" \
    "*"

# Print summary
print_header "Test Summary"
echo -e "Total Tests: $TOTAL_TESTS"
echo -e "${GREEN}Passed: $PASSED_TESTS${NC}"
echo -e "${RED}Failed: $FAILED_TESTS${NC}"

if [ $FAILED_TESTS -eq 0 ]; then
    print_pass "All tests passed!"
    exit 0
else
    print_fail "$FAILED_TESTS test(s) failed"
    exit 1
fi