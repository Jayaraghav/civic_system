# NGO Module - API Testing Guide

This guide provides comprehensive curl commands to test all NGO module endpoints.

## Prerequisites

- Application must be running on `http://localhost:8080`
- Valid NGO and Officer user accounts must exist
- `curl` command must be available
- `jq` (optional, for JSON formatting)

## Authentication

First, get authentication tokens for NGO and Officer users:

### Get NGO Token
```bash
curl -X POST "http://localhost:8080/api/auth/login" \
  -H "Content-Type: application/json" \
  -d '{
    "username": "ngo_user",
    "password": "password"
  }'
```

Response:
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "user": {...}
}
```

### Get Officer Token
```bash
curl -X POST "http://localhost:8080/api/auth/login" \
  -H "Content-Type: application/json" \
  -d '{
    "username": "officer_user",
    "password": "password"
  }'
```

Save the tokens as environment variables:
```bash
export NGO_TOKEN="eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
export OFFICER_TOKEN="eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
```

---

## NGO Endpoints

### 1. Get Nearby Complaints (within 20km radius)

**Endpoint:** `GET /api/ngo/complaints`

**Description:** Retrieves all complaints within the NGO's operating radius (default 20km)

```bash
curl -X GET "http://localhost:8080/api/ngo/complaints" \
  -H "Authorization: Bearer $NGO_TOKEN" \
  -H "Content-Type: application/json"
```

**Query Parameters:**
- `page` (optional): Page number (0-indexed)
- `size` (optional): Page size (default 20)
- `sort` (optional): Sort field (default: createdAt, DESC)

**With Pagination:**
```bash
curl -X GET "http://localhost:8080/api/ngo/complaints?page=0&size=10&sort=createdAt,desc" \
  -H "Authorization: Bearer $NGO_TOKEN" \
  -H "Content-Type: application/json"
```

**Expected Response:**
```json
{
  "content": [
    {
      "complaintId": "C09H2",
      "description": "Pothole on main road",
      "severity": "HIGH",
      "category": "ROAD_MAINTENANCE",
      "subCategory": "POTHOLE",
      "status": "ASSIGNED",
      "imageUrl": "https://s3.amazonaws.com/...",
      "latitude": 28.7041,
      "longitude": 77.1025,
      "distanceKm": 5.2,
      "raisedByName": "citizen_user",
      "departmentName": "Public Works",
      "assignedToName": "field_worker_1",
      "proposalStatus": "PENDING",
      "createdAt": "2025-01-15T10:30:00Z"
    }
  ],
  "totalElements": 45,
  "totalPages": 5,
  "currentPage": 0
}
```

---

### 2. Get Specific Complaint Detail

**Endpoint:** `GET /api/ngo/complaints/{complaintId}`

**Description:** Retrieve detailed information about a specific complaint

```bash
curl -X GET "http://localhost:8080/api/ngo/complaints/C09H2" \
  -H "Authorization: Bearer $NGO_TOKEN" \
  -H "Content-Type: application/json"
```

**Expected Response:** Same as individual complaint from the list above

---

### 3. Submit NGO Proposal

**Endpoint:** `POST /api/ngo/complaints/proposals/submit`

**Description:** NGO submits a proposal to handle a complaint

```bash
curl -X POST "http://localhost:8080/api/ngo/complaints/proposals/submit" \
  -H "Authorization: Bearer $NGO_TOKEN" \
  -H "Content-Type: multipart/form-data" \
  -F "data='{
    \"complaintId\": \"C09H2\",
    \"proposalNote\": \"We have specialized equipment and can fix this within 3 days\"
  }'"
```

**Required Fields:**
- `complaintId`: The complaint ID to propose for
- `proposalNote`: Explanation of how NGO will handle it (max 1000 chars)

**Expected Response:**
```json
{
  "proposalId": "C09H2_NGO_PROP_A1B2C3D4",
  "complaintId": "C09H2",
  "ngoName": "Environmental NGO",
  "proposalNote": "We have specialized equipment and can fix this within 3 days",
  "status": "PENDING",
  "decisionNote": null,
  "decidedByName": null,
  "decidedAt": null,
  "createdAt": "2025-01-15T11:00:00Z"
}
```

---

### 4. Get My Proposals

**Endpoint:** `GET /api/ngo/complaints/proposals/my-proposals`

**Description:** Get all proposals submitted by authenticated NGO

```bash
curl -X GET "http://localhost:8080/api/ngo/complaints/proposals/my-proposals" \
  -H "Authorization: Bearer $NGO_TOKEN" \
  -H "Content-Type: application/json"
```

**With Pagination:**
```bash
curl -X GET "http://localhost:8080/api/ngo/complaints/proposals/my-proposals?page=0&size=10" \
  -H "Authorization: Bearer $NGO_TOKEN" \
  -H "Content-Type: application/json"
```

---

### 5. Get Pending Proposals

**Endpoint:** `GET /api/ngo/complaints/proposals/pending`

**Description:** Get proposals awaiting officer review

```bash
curl -X GET "http://localhost:8080/api/ngo/complaints/proposals/pending" \
  -H "Authorization: Bearer $NGO_TOKEN" \
  -H "Content-Type: application/json"
```

---

### 6. Get Approved Proposals

**Endpoint:** `GET /api/ngo/complaints/proposals/approved`

**Description:** Get approved proposals (NGO can now submit solutions)

```bash
curl -X GET "http://localhost:8080/api/ngo/complaints/proposals/approved" \
  -H "Authorization: Bearer $NGO_TOKEN" \
  -H "Content-Type: application/json"
```

---

### 7. Get Rejected Proposals

**Endpoint:** `GET /api/ngo/complaints/proposals/rejected`

**Description:** Get rejected proposals

```bash
curl -X GET "http://localhost:8080/api/ngo/complaints/proposals/rejected" \
  -H "Authorization: Bearer $NGO_TOKEN" \
  -H "Content-Type: application/json"
```

---

### 8. Get Proposal Detail

**Endpoint:** `GET /api/ngo/complaints/proposals/{proposalId}`

**Description:** Get detailed view of a specific proposal

```bash
curl -X GET "http://localhost:8080/api/ngo/complaints/proposals/C09H2_NGO_PROP_A1B2C3D4" \
  -H "Authorization: Bearer $NGO_TOKEN" \
  -H "Content-Type: application/json"
```

---

### 9. Submit NGO Solution

**Endpoint:** `POST /api/ngo/complaints/solutions/submit`

**Description:** NGO submits solution with image (only for approved proposals)

**Requirements:**
- Proposal must be in APPROVED status
- Must include solution image file
- Must include coordinates and description

```bash
curl -X POST "http://localhost:8080/api/ngo/complaints/solutions/submit" \
  -H "Authorization: Bearer $NGO_TOKEN" \
  -F "proposalId=C09H2_NGO_PROP_A1B2C3D4" \
  -F "imageFile=@/path/to/solution_image.jpg" \
  -F "data='{
    \"solutionNote\": \"Road pothole has been filled and compacted properly\",
    \"latitude\": 28.7041,
    \"longitude\": 77.1025
  }'"
```

**Required Fields:**
- `proposalId`: The approved proposal ID
- `imageFile`: Solution image (multipart file)
- `solutionNote`: Description of solution (max 1000 chars)
- `latitude`: Implementation latitude (required)
- `longitude`: Implementation longitude (required)

**Expected Response:**
```json
{
  "solutionId": "C09H2_NGO_SOL_X1Y2Z3W4",
  "complaintId": "C09H2",
  "proposalId": "C09H2_NGO_PROP_A1B2C3D4",
  "ngoName": "Environmental NGO",
  "solutionImageUrl": "https://s3.amazonaws.com/ngo-solutions/...",
  "solutionNote": "Road pothole has been filled and compacted properly",
  "latitude": 28.7041,
  "longitude": 77.1025,
  "status": "PENDING",
  "decisionNote": null,
  "decidedByName": null,
  "decidedAt": null,
  "createdAt": "2025-01-15T12:00:00Z"
}
```

---

### 10. Get My Solutions

**Endpoint:** `GET /api/ngo/complaints/solutions/my-solutions`

**Description:** Get all solutions submitted by NGO

```bash
curl -X GET "http://localhost:8080/api/ngo/complaints/solutions/my-solutions" \
  -H "Authorization: Bearer $NGO_TOKEN" \
  -H "Content-Type: application/json"
```

---

### 11. Get Pending Solutions

**Endpoint:** `GET /api/ngo/complaints/solutions/pending`

**Description:** Get solutions awaiting officer review

```bash
curl -X GET "http://localhost:8080/api/ngo/complaints/solutions/pending" \
  -H "Authorization: Bearer $NGO_TOKEN" \
  -H "Content-Type: application/json"
```

---

### 12. Get Approved Solutions

**Endpoint:** `GET /api/ngo/complaints/solutions/approved`

**Description:** Get approved/completed solutions

```bash
curl -X GET "http://localhost:8080/api/ngo/complaints/solutions/approved" \
  -H "Authorization: Bearer $NGO_TOKEN" \
  -H "Content-Type: application/json"
```

---

### 13. Get Rejected Solutions

**Endpoint:** `GET /api/ngo/complaints/solutions/rejected`

**Description:** Get rejected solutions (NGO needs to resubmit)

```bash
curl -X GET "http://localhost:8080/api/ngo/complaints/solutions/rejected" \
  -H "Authorization: Bearer $NGO_TOKEN" \
  -H "Content-Type: application/json"
```

---

### 14. Get Solution Detail

**Endpoint:** `GET /api/ngo/complaints/solutions/{solutionId}`

**Description:** Get detailed view of a specific solution

```bash
curl -X GET "http://localhost:8080/api/ngo/complaints/solutions/C09H2_NGO_SOL_X1Y2Z3W4" \
  -H "Authorization: Bearer $NGO_TOKEN" \
  -H "Content-Type: application/json"
```

---

## Officer Management Endpoints

### 15. Get Proposals for Complaint

**Endpoint:** `GET /api/officers/ngo/proposals/complaint/{complaintId}`

**Description:** Officer views all NGO proposals for a specific complaint

```bash
curl -X GET "http://localhost:8080/api/officers/ngo/proposals/complaint/C09H2" \
  -H "Authorization: Bearer $OFFICER_TOKEN" \
  -H "Content-Type: application/json"
```

**Expected Response:**
```json
{
  "content": [
    {
      "proposalId": "C09H2_NGO_PROP_A1B2C3D4",
      "complaintId": "C09H2",
      "ngoName": "Environmental NGO",
      "proposalNote": "We have specialized equipment...",
      "status": "PENDING",
      "createdAt": "2025-01-15T11:00:00Z"
    },
    {
      "proposalId": "C09H2_NGO_PROP_E5F6G7H8",
      "complaintId": "C09H2",
      "ngoName": "Local Community Support",
      "proposalNote": "Our team can handle this...",
      "status": "PENDING",
      "createdAt": "2025-01-15T11:05:00Z"
    }
  ],
  "totalElements": 2,
  "totalPages": 1,
  "currentPage": 0
}
```

---

### 16. Get Approved Proposals for Complaint

**Endpoint:** `GET /api/officers/ngo/proposals/complaint/{complaintId}/approved`

**Description:** Get only approved proposals for a complaint

```bash
curl -X GET "http://localhost:8080/api/officers/ngo/proposals/complaint/C09H2/approved" \
  -H "Authorization: Bearer $OFFICER_TOKEN" \
  -H "Content-Type: application/json"
```

---

### 17. Officer Approve Proposal

**Endpoint:** `POST /api/officers/ngo/proposals/{proposalId}/approve`

**Description:** Officer approves an NGO proposal

```bash
curl -X POST "http://localhost:8080/api/officers/ngo/proposals/C09H2_NGO_PROP_A1B2C3D4/approve" \
  -H "Authorization: Bearer $OFFICER_TOKEN" \
  -H "Content-Type: application/json" \
  -d 'decisionNote=Approved+-+NGO+has+proven+track+record'
```

**Query Parameters:**
- `decisionNote` (optional): Reason for approval

**Alternative with JSON:**
```bash
curl -X POST "http://localhost:8080/api/officers/ngo/proposals/C09H2_NGO_PROP_A1B2C3D4/approve?decisionNote=Approved" \
  -H "Authorization: Bearer $OFFICER_TOKEN"
```

**Expected Response:**
```json
{
  "proposalId": "C09H2_NGO_PROP_A1B2C3D4",
  "complaintId": "C09H2",
  "ngoName": "Environmental NGO",
  "proposalNote": "We have specialized equipment...",
  "status": "APPROVED",
  "decisionNote": "Approved - NGO has proven track record",
  "decidedByName": "officer_user",
  "decidedAt": "2025-01-15T11:30:00Z",
  "createdAt": "2025-01-15T11:00:00Z"
}
```

---

### 18. Officer Reject Proposal

**Endpoint:** `POST /api/officers/ngo/proposals/{proposalId}/reject`

**Description:** Officer rejects an NGO proposal

```bash
curl -X POST "http://localhost:8080/api/officers/ngo/proposals/C09H2_NGO_PROP_A1B2C3D4/reject" \
  -H "Authorization: Bearer $OFFICER_TOKEN" \
  -d 'decisionNote=NGO+lacks+required+certifications'
```

**Query Parameters:**
- `decisionNote` (optional): Reason for rejection

---

### 19. Get Solutions for Complaint

**Endpoint:** `GET /api/officers/ngo/solutions/complaint/{complaintId}`

**Description:** Officer views all solutions submitted for a complaint

```bash
curl -X GET "http://localhost:8080/api/officers/ngo/solutions/complaint/C09H2" \
  -H "Authorization: Bearer $OFFICER_TOKEN" \
  -H "Content-Type: application/json"
```

---

### 20. Officer Approve Solution

**Endpoint:** `POST /api/officers/ngo/solutions/{solutionId}/approve`

**Description:** Officer approves a solution (marks complaint as RESOLVED)

```bash
curl -X POST "http://localhost:8080/api/officers/ngo/solutions/C09H2_NGO_SOL_X1Y2Z3W4/approve" \
  -H "Authorization: Bearer $OFFICER_TOKEN" \
  -d 'decisionNote=Excellent+work+completed'
```

**Effects:**
- Solution status → COMPLETED
- Complaint status → RESOLVED
- Complaint is closed

---

### 21. Officer Reject Solution

**Endpoint:** `POST /api/officers/ngo/solutions/{solutionId}/reject`

**Description:** Officer rejects a solution (NGO can resubmit)

```bash
curl -X POST "http://localhost:8080/api/officers/ngo/solutions/C09H2_NGO_SOL_X1Y2Z3W4/reject" \
  -H "Authorization: Bearer $OFFICER_TOKEN" \
  -d 'decisionNote=Quality+not+satisfactory'
```

**Effects:**
- Solution status → REJECTED
- Complaint remains ASSIGNED
- NGO can submit new solution for same proposal

---

## Error Handling

All endpoints return error responses with appropriate HTTP status codes:

### 400 Bad Request
```bash
curl -X POST "http://localhost:8080/api/ngo/complaints/proposals/submit" \
  -H "Authorization: Bearer $NGO_TOKEN" \
  -H "Content-Type: multipart/form-data" \
  -F "data='{\"complaintId\": \"\"}'"
```

Response:
```json
{
  "status": 400,
  "message": "Validation failed",
  "errors": {
    "complaintId": "Complaint ID is required"
  }
}
```

### 401 Unauthorized
```bash
curl -X GET "http://localhost:8080/api/ngo/complaints" \
  -H "Content-Type: application/json"
```

Response:
```json
{
  "status": 401,
  "message": "Unauthorized - Missing or invalid token"
}
```

### 403 Forbidden
```bash
curl -X GET "http://localhost:8080/api/ngo/complaints" \
  -H "Authorization: Bearer $OFFICER_TOKEN"
```

Response:
```json
{
  "status": 403,
  "message": "Access denied - You don't have permission to access this resource"
}
```

### 404 Not Found
```bash
curl -X GET "http://localhost:8080/api/ngo/complaints/INVALID_ID" \
  -H "Authorization: Bearer $NGO_TOKEN"
```

Response:
```json
{
  "status": 404,
  "message": "Complaint not found: INVALID_ID"
}
```

### 409 Conflict
```bash
curl -X POST "http://localhost:8080/api/ngo/complaints/proposals/submit" \
  -H "Authorization: Bearer $NGO_TOKEN" \
  -F "data='{\"complaintId\": \"C09H2\", \"proposalNote\": \"Test\"}'"
```

Response (if NGO already has proposal):
```json
{
  "status": 409,
  "message": "NGO already has a proposal for this complaint"
}
```

---

## Testing Workflow Example

Here's a complete workflow to test the entire NGO module:

```bash
#!/bin/bash

# 1. Get tokens
echo "Step 1: Authentication"
NGO_TOKEN=$(curl -s -X POST "http://localhost:8080/api/auth/login" \
  -H "Content-Type: application/json" \
  -d '{"username":"ngo_user","password":"password"}' | jq -r '.token')
OFFICER_TOKEN=$(curl -s -X POST "http://localhost:8080/api/auth/login" \
  -H "Content-Type: application/json" \
  -d '{"username":"officer_user","password":"password"}' | jq -r '.token')

echo "NGO Token: $NGO_TOKEN"
echo "Officer Token: $OFFICER_TOKEN"
echo ""

# 2. NGO views nearby complaints
echo "Step 2: NGO views nearby complaints"
COMPLAINTS=$(curl -s -X GET "http://localhost:8080/api/ngo/complaints?page=0&size=5" \
  -H "Authorization: Bearer $NGO_TOKEN")
echo "$COMPLAINTS" | jq '.'
COMPLAINT_ID=$(echo "$COMPLAINTS" | jq -r '.content[0].complaintId')
echo "Selected complaint: $COMPLAINT_ID"
echo ""

# 3. NGO submits proposal
echo "Step 3: NGO submits proposal"
PROPOSAL=$(curl -s -X POST "http://localhost:8080/api/ngo/complaints/proposals/submit" \
  -H "Authorization: Bearer $NGO_TOKEN" \
  -F "data='{\"complaintId\":\"$COMPLAINT_ID\",\"proposalNote\":\"We can fix this\"}'")
echo "$PROPOSAL" | jq '.'
PROPOSAL_ID=$(echo "$PROPOSAL" | jq -r '.proposalId')
echo "Created proposal: $PROPOSAL_ID"
echo ""

# 4. Officer approves proposal
echo "Step 4: Officer approves proposal"
curl -s -X POST "http://localhost:8080/api/officers/ngo/proposals/$PROPOSAL_ID/approve?decisionNote=Approved" \
  -H "Authorization: Bearer $OFFICER_TOKEN" | jq '.'
echo ""

# 5. NGO submits solution
echo "Step 5: NGO submits solution"
SOLUTION=$(curl -s -X POST "http://localhost:8080/api/ngo/complaints/solutions/submit" \
  -H "Authorization: Bearer $NGO_TOKEN" \
  -F "proposalId=$PROPOSAL_ID" \
  -F "imageFile=@/path/to/image.jpg" \
  -F "data='{\"solutionNote\":\"Fixed\",\"latitude\":28.7041,\"longitude\":77.1025}'")
echo "$SOLUTION" | jq '.'
SOLUTION_ID=$(echo "$SOLUTION" | jq -r '.solutionId')
echo "Created solution: $SOLUTION_ID"
echo ""

# 6. Officer approves solution
echo "Step 6: Officer approves solution"
curl -s -X POST "http://localhost:8080/api/officers/ngo/solutions/$SOLUTION_ID/approve?decisionNote=Excellent" \
  -H "Authorization: Bearer $OFFICER_TOKEN" | jq '.'
echo ""

echo "Complete workflow finished!"
```

---

## Notes

- All timestamps are in ISO 8601 format (UTC)
- Distance is calculated in kilometers
- Images are stored in S3 and accessible via returned URLs
- Proposal and solution IDs are auto-generated with format: `{COMPLAINT_ID}_NGO_PROP/SOL_{RANDOM}`
- NGO can only see complaints within their configured operating radius
- Multiple NGOs can propose for the same complaint, but officer can approve only one
- If solution is rejected, NGO can resubmit a new solution
- Once solution is approved, the complaint status becomes RESOLVED and cannot be modified
