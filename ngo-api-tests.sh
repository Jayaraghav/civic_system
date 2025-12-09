#!/bin/bash

# NGO Module - Comprehensive API Testing Script
# This script tests all NGO endpoints using curl

# Base URL
BASE_URL="http://localhost:8080"

# Sample credentials (update these with actual test user credentials)
NGO_USERNAME="ngo_user"
NGO_PASSWORD="password"
OFFICER_USERNAME="officer_user"
OFFICER_PASSWORD="password"

# Helper function to get auth token
get_token() {
    local username=$1
    local password=$2
    
    curl -s -X POST "$BASE_URL/api/auth/login" \
        -H "Content-Type: application/json" \
        -d "{\"username\":\"$username\",\"password\":\"$password\"}" \
        | jq -r '.token'
}

# Get tokens
echo "Fetching authentication tokens..."
NGO_TOKEN=$(get_token "$NGO_USERNAME" "$NGO_PASSWORD")
OFFICER_TOKEN=$(get_token "$OFFICER_USERNAME" "$OFFICER_PASSWORD")

echo "NGO Token: $NGO_TOKEN"
echo "Officer Token: $OFFICER_TOKEN"
echo ""

# ============================================
# NGO COMPLAINT ENDPOINTS (NGO View)
# ============================================
echo "=========================================="
echo "1. GET NEARBY COMPLAINTS (within 20km radius)"
echo "=========================================="
curl -X GET "$BASE_URL/api/ngo/complaints" \
    -H "Authorization: Bearer $NGO_TOKEN" \
    -H "Content-Type: application/json" | jq '.'

echo ""
echo ""

# ============================================
echo "=========================================="
echo "2. GET SPECIFIC COMPLAINT DETAIL"
echo "=========================================="
# Note: Replace {complaintId} with an actual complaint ID from the system
COMPLAINT_ID="C09H2"
curl -X GET "$BASE_URL/api/ngo/complaints/$COMPLAINT_ID" \
    -H "Authorization: Bearer $NGO_TOKEN" \
    -H "Content-Type: application/json" | jq '.'

echo ""
echo ""

# ============================================
# NGO PROPOSAL ENDPOINTS
# ============================================
echo "=========================================="
echo "3. SUBMIT NGO PROPOSAL"
echo "=========================================="
curl -X POST "$BASE_URL/api/ngo/complaints/proposals/submit" \
    -H "Authorization: Bearer $NGO_TOKEN" \
    -H "Content-Type: multipart/form-data" \
    -F "data='{\"complaintId\":\"$COMPLAINT_ID\",\"proposalNote\":\"We have the expertise and resources to resolve this issue within 5 days\"}'" | jq '.'

echo ""
echo ""

echo "=========================================="
echo "4. GET MY PROPOSALS (NGO)"
echo "=========================================="
curl -X GET "$BASE_URL/api/ngo/complaints/proposals/my-proposals" \
    -H "Authorization: Bearer $NGO_TOKEN" \
    -H "Content-Type: application/json" | jq '.'

echo ""
echo ""

echo "=========================================="
echo "5. GET PENDING PROPOSALS (NGO)"
echo "=========================================="
curl -X GET "$BASE_URL/api/ngo/complaints/proposals/pending" \
    -H "Authorization: Bearer $NGO_TOKEN" \
    -H "Content-Type: application/json" | jq '.'

echo ""
echo ""

echo "=========================================="
echo "6. GET APPROVED PROPOSALS (NGO)"
echo "=========================================="
curl -X GET "$BASE_URL/api/ngo/complaints/proposals/approved" \
    -H "Authorization: Bearer $NGO_TOKEN" \
    -H "Content-Type: application/json" | jq '.'

echo ""
echo ""

echo "=========================================="
echo "7. GET REJECTED PROPOSALS (NGO)"
echo "=========================================="
curl -X GET "$BASE_URL/api/ngo/complaints/proposals/rejected" \
    -H "Authorization: Bearer $NGO_TOKEN" \
    -H "Content-Type: application/json" | jq '.'

echo ""
echo ""

echo "=========================================="
echo "8. GET PROPOSAL DETAIL (NGO)"
echo "=========================================="
# Note: Replace {proposalId} with an actual proposal ID
PROPOSAL_ID="C09H2_NGO_PROP_ABC123"
curl -X GET "$BASE_URL/api/ngo/complaints/proposals/$PROPOSAL_ID" \
    -H "Authorization: Bearer $NGO_TOKEN" \
    -H "Content-Type: application/json" | jq '.'

echo ""
echo ""

# ============================================
# NGO SOLUTION ENDPOINTS
# ============================================
echo "=========================================="
echo "9. SUBMIT NGO SOLUTION (with image)"
echo "=========================================="
# Create a test image or use an existing one
curl -X POST "$BASE_URL/api/ngo/complaints/solutions/submit" \
    -H "Authorization: Bearer $NGO_TOKEN" \
    -F "proposalId=$PROPOSAL_ID" \
    -F "imageFile=@/path/to/test/image.jpg" \
    -F "data='{\"solutionNote\":\"Road pothole filled and leveled properly\",\"latitude\":28.7041,\"longitude\":77.1025}'" | jq '.'

echo ""
echo ""

echo "=========================================="
echo "10. GET MY SOLUTIONS (NGO)"
echo "=========================================="
curl -X GET "$BASE_URL/api/ngo/complaints/solutions/my-solutions" \
    -H "Authorization: Bearer $NGO_TOKEN" \
    -H "Content-Type: application/json" | jq '.'

echo ""
echo ""

echo "=========================================="
echo "11. GET PENDING SOLUTIONS (NGO)"
echo "=========================================="
curl -X GET "$BASE_URL/api/ngo/complaints/solutions/pending" \
    -H "Authorization: Bearer $NGO_TOKEN" \
    -H "Content-Type: application/json" | jq '.'

echo ""
echo ""

echo "=========================================="
echo "12. GET APPROVED SOLUTIONS (NGO)"
echo "=========================================="
curl -X GET "$BASE_URL/api/ngo/complaints/solutions/approved" \
    -H "Authorization: Bearer $NGO_TOKEN" \
    -H "Content-Type: application/json" | jq '.'

echo ""
echo ""

echo "=========================================="
echo "13. GET REJECTED SOLUTIONS (NGO)"
echo "=========================================="
curl -X GET "$BASE_URL/api/ngo/complaints/solutions/rejected" \
    -H "Authorization: Bearer $NGO_TOKEN" \
    -H "Content-Type: application/json" | jq '.'

echo ""
echo ""

echo "=========================================="
echo "14. GET SOLUTION DETAIL (NGO)"
echo "=========================================="
# Note: Replace {solutionId} with an actual solution ID
SOLUTION_ID="C09H2_NGO_SOL_XYZ789"
curl -X GET "$BASE_URL/api/ngo/complaints/solutions/$SOLUTION_ID" \
    -H "Authorization: Bearer $NGO_TOKEN" \
    -H "Content-Type: application/json" | jq '.'

echo ""
echo ""

# ============================================
# OFFICER MANAGEMENT ENDPOINTS
# ============================================
echo "=========================================="
echo "15. GET PROPOSALS FOR COMPLAINT (Officer)"
echo "=========================================="
curl -X GET "$BASE_URL/api/officers/ngo/proposals/complaint/$COMPLAINT_ID" \
    -H "Authorization: Bearer $OFFICER_TOKEN" \
    -H "Content-Type: application/json" | jq '.'

echo ""
echo ""

echo "=========================================="
echo "16. GET APPROVED PROPOSALS FOR COMPLAINT (Officer)"
echo "=========================================="
curl -X GET "$BASE_URL/api/officers/ngo/proposals/complaint/$COMPLAINT_ID/approved" \
    -H "Authorization: Bearer $OFFICER_TOKEN" \
    -H "Content-Type: application/json" | jq '.'

echo ""
echo ""

echo "=========================================="
echo "17. OFFICER APPROVE PROPOSAL"
echo "=========================================="
curl -X POST "$BASE_URL/api/officers/ngo/proposals/$PROPOSAL_ID/approve" \
    -H "Authorization: Bearer $OFFICER_TOKEN" \
    -H "Content-Type: application/json" \
    -d '{"decisionNote":"Approved - NGO has good track record"}' | jq '.'

echo ""
echo ""

echo "=========================================="
echo "18. OFFICER REJECT PROPOSAL"
echo "=========================================="
curl -X POST "$BASE_URL/api/officers/ngo/proposals/$PROPOSAL_ID/reject" \
    -H "Authorization: Bearer $OFFICER_TOKEN" \
    -H "Content-Type: application/json" \
    -d '{"decisionNote":"NGO lacks required equipment"}' | jq '.'

echo ""
echo ""

echo "=========================================="
echo "19. GET SOLUTIONS FOR COMPLAINT (Officer)"
echo "=========================================="
curl -X GET "$BASE_URL/api/officers/ngo/solutions/complaint/$COMPLAINT_ID" \
    -H "Authorization: Bearer $OFFICER_TOKEN" \
    -H "Content-Type: application/json" | jq '.'

echo ""
echo ""

echo "=========================================="
echo "20. OFFICER APPROVE SOLUTION"
echo "=========================================="
curl -X POST "$BASE_URL/api/officers/ngo/solutions/$SOLUTION_ID/approve" \
    -H "Authorization: Bearer $OFFICER_TOKEN" \
    -H "Content-Type: application/json" \
    -d '{"decisionNote":"Excellent work! Complaint resolved."}' | jq '.'

echo ""
echo ""

echo "=========================================="
echo "21. OFFICER REJECT SOLUTION"
echo "=========================================="
curl -X POST "$BASE_URL/api/officers/ngo/solutions/$SOLUTION_ID/reject" \
    -H "Authorization: Bearer $OFFICER_TOKEN" \
    -H "Content-Type: application/json" \
    -d '{"decisionNote":"Quality not up to standard. Please resubmit."}' | jq '.'

echo ""
echo ""

echo "=========================================="
echo "Testing Complete!"
echo "=========================================="
