# NGO Module - Quick Curl Reference

## Authentication
```bash
# Get NGO Token
curl -X POST "http://localhost:8080/api/auth/login" \
  -H "Content-Type: application/json" \
  -d '{"username":"ngo_user","password":"password"}' | jq '.token' -r

# Get Officer Token
curl -X POST "http://localhost:8080/api/auth/login" \
  -H "Content-Type: application/json" \
  -d '{"username":"officer_user","password":"password"}' | jq '.token' -r

# Save tokens
export NGO_TOKEN="your_ngo_token_here"
export OFFICER_TOKEN="your_officer_token_here"
```

---

## NGO - View Nearby Complaints
```bash
curl -X GET "http://localhost:8080/api/ngo/complaints?page=0&size=10" \
  -H "Authorization: Bearer $NGO_TOKEN" \
  -H "Content-Type: application/json" | jq
```

---

## NGO - Get Complaint Detail
```bash
curl -X GET "http://localhost:8080/api/ngo/complaints/C09H2" \
  -H "Authorization: Bearer $NGO_TOKEN" | jq
```

---

## NGO - Submit Proposal
```bash
curl -X POST "http://localhost:8080/api/ngo/complaints/proposals/submit" \
  -H "Authorization: Bearer $NGO_TOKEN" \
  -H "Content-Type: multipart/form-data" \
  -F "data='{\"complaintId\":\"C09H2\",\"proposalNote\":\"We can fix this\"}'"
```

---

## NGO - Get My Proposals
```bash
curl -X GET "http://localhost:8080/api/ngo/complaints/proposals/my-proposals" \
  -H "Authorization: Bearer $NGO_TOKEN" | jq
```

---

## NGO - Get Pending Proposals
```bash
curl -X GET "http://localhost:8080/api/ngo/complaints/proposals/pending" \
  -H "Authorization: Bearer $NGO_TOKEN" | jq
```

---

## NGO - Get Approved Proposals
```bash
curl -X GET "http://localhost:8080/api/ngo/complaints/proposals/approved" \
  -H "Authorization: Bearer $NGO_TOKEN" | jq
```

---

## NGO - Submit Solution (with image)
```bash
curl -X POST "http://localhost:8080/api/ngo/complaints/solutions/submit" \
  -H "Authorization: Bearer $NGO_TOKEN" \
  -F "proposalId=C09H2_NGO_PROP_ABC123" \
  -F "imageFile=@./solution_image.jpg" \
  -F "data='{\"solutionNote\":\"Fixed the issue\",\"latitude\":28.7041,\"longitude\":77.1025}'"
```

---

## NGO - Get My Solutions
```bash
curl -X GET "http://localhost:8080/api/ngo/complaints/solutions/my-solutions" \
  -H "Authorization: Bearer $NGO_TOKEN" | jq
```

---

## NGO - Get Pending Solutions
```bash
curl -X GET "http://localhost:8080/api/ngo/complaints/solutions/pending" \
  -H "Authorization: Bearer $NGO_TOKEN" | jq
```

---

## Officer - Get Proposals for Complaint
```bash
curl -X GET "http://localhost:8080/api/officers/ngo/proposals/complaint/C09H2" \
  -H "Authorization: Bearer $OFFICER_TOKEN" | jq
```

---

## Officer - Approve Proposal
```bash
curl -X POST "http://localhost:8080/api/officers/ngo/proposals/C09H2_NGO_PROP_ABC123/approve" \
  -H "Authorization: Bearer $OFFICER_TOKEN" \
  -d "decisionNote=Approved"
```

---

## Officer - Reject Proposal
```bash
curl -X POST "http://localhost:8080/api/officers/ngo/proposals/C09H2_NGO_PROP_ABC123/reject" \
  -H "Authorization: Bearer $OFFICER_TOKEN" \
  -d "decisionNote=Needs more info"
```

---

## Officer - Get Solutions for Complaint
```bash
curl -X GET "http://localhost:8080/api/officers/ngo/solutions/complaint/C09H2" \
  -H "Authorization: Bearer $OFFICER_TOKEN" | jq
```

---

## Officer - Approve Solution
```bash
curl -X POST "http://localhost:8080/api/officers/ngo/solutions/C09H2_NGO_SOL_XYZ789/approve" \
  -H "Authorization: Bearer $OFFICER_TOKEN" \
  -d "decisionNote=Excellent"
```

---

## Officer - Reject Solution
```bash
curl -X POST "http://localhost:8080/api/officers/ngo/solutions/C09H2_NGO_SOL_XYZ789/reject" \
  -H "Authorization: Bearer $OFFICER_TOKEN" \
  -d "decisionNote=Not satisfactory"
```

---

## Useful Tools

### Format JSON output
```bash
curl ... | jq '.'
```

### Get specific field
```bash
curl ... | jq '.content[0].complaintId'
```

### Pretty print with colors
```bash
curl ... | jq -C '.'
```

### Save response to file
```bash
curl ... | jq '.' > response.json
```

### Count items in array
```bash
curl ... | jq '.content | length'
```

---

## Error Responses

### 400 Bad Request
Missing required field
```
{"status":400,"message":"Validation failed","errors":{"complaintId":"Complaint ID is required"}}
```

### 401 Unauthorized
Invalid or missing token
```
{"status":401,"message":"Unauthorized - Missing or invalid token"}
```

### 403 Forbidden
Insufficient permissions (e.g., NGO trying to use officer endpoint)
```
{"status":403,"message":"Access denied - You don't have permission"}
```

### 404 Not Found
Resource doesn't exist
```
{"status":404,"message":"Complaint not found: INVALID_ID"}
```

### 409 Conflict
Business logic violation
```
{"status":409,"message":"NGO already has a proposal for this complaint"}
```

---

## Complete Workflow Example

```bash
#!/bin/bash

# Setup
NGO_TOKEN=$(curl -s -X POST "http://localhost:8080/api/auth/login" -H "Content-Type: application/json" -d '{"username":"ngo_user","password":"password"}' | jq -r '.token')
OFFICER_TOKEN=$(curl -s -X POST "http://localhost:8080/api/auth/login" -H "Content-Type: application/json" -d '{"username":"officer_user","password":"password"}' | jq -r '.token')

# 1. Get nearby complaints
COMPLAINTS=$(curl -s -X GET "http://localhost:8080/api/ngo/complaints?page=0&size=5" -H "Authorization: Bearer $NGO_TOKEN")
COMPLAINT_ID=$(echo "$COMPLAINTS" | jq -r '.content[0].complaintId')
echo "Selected complaint: $COMPLAINT_ID"

# 2. Submit proposal
PROPOSAL=$(curl -s -X POST "http://localhost:8080/api/ngo/complaints/proposals/submit" \
  -H "Authorization: Bearer $NGO_TOKEN" \
  -F "data='{\"complaintId\":\"$COMPLAINT_ID\",\"proposalNote\":\"We can fix this\"}'")
PROPOSAL_ID=$(echo "$PROPOSAL" | jq -r '.proposalId')
echo "Created proposal: $PROPOSAL_ID"

# 3. Officer approves
curl -s -X POST "http://localhost:8080/api/officers/ngo/proposals/$PROPOSAL_ID/approve?decisionNote=Approved" \
  -H "Authorization: Bearer $OFFICER_TOKEN" | jq '.status'

# 4. Submit solution
SOLUTION=$(curl -s -X POST "http://localhost:8080/api/ngo/complaints/solutions/submit" \
  -H "Authorization: Bearer $NGO_TOKEN" \
  -F "proposalId=$PROPOSAL_ID" \
  -F "imageFile=@./image.jpg" \
  -F "data='{\"solutionNote\":\"Fixed\",\"latitude\":28.7041,\"longitude\":77.1025}'")
SOLUTION_ID=$(echo "$SOLUTION" | jq -r '.solutionId')
echo "Created solution: $SOLUTION_ID"

# 5. Officer approves solution
curl -s -X POST "http://localhost:8080/api/officers/ngo/solutions/$SOLUTION_ID/approve?decisionNote=Done" \
  -H "Authorization: Bearer $OFFICER_TOKEN" | jq '.status'
```

---

## Troubleshooting

### "curl: command not found"
Install curl or use PowerShell's equivalent (`Invoke-WebRequest`)

### "jq: command not found"
Install jq for JSON formatting, or remove `| jq` from commands

### 401 Unauthorized
- Token might be expired
- Make sure to use correct token
- Check token format (starts with Bearer)

### 403 Forbidden
- NGO using officer endpoints or vice versa
- Check role/permissions

### Connection refused
- Make sure application is running
- Check if port 8080 is correct

### CORS errors
- Likely running frontend on different port
- Check CORS configuration in application
