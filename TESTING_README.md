# NGO Module - Testing Documentation

This folder contains comprehensive testing documentation and scripts for the NGO module.

## Files Included

### 1. **CURL_COMMANDS.txt** (START HERE)
Quick reference with ready-to-use curl commands. Simply copy and paste into your terminal.
- All 23 API endpoints listed
- Examples with placeholders
- Complete workflow example
- Tips and tricks

### 2. **CURL_REFERENCE.md**
Detailed markdown reference guide with:
- Authentication instructions
- Individual endpoint documentation
- Error handling examples
- Troubleshooting guide
- Complete workflow script

### 3. **NGO_API_TESTING_GUIDE.md**
Comprehensive testing guide with:
- Detailed endpoint descriptions
- Request/response examples
- All query parameters explained
- Error scenarios and responses
- Professional workflows

### 4. **ngo-api-tests.sh** (Linux/Mac)
Automated bash script that tests all endpoints:
- Auto-authentication
- Sequential testing of all 21 endpoints
- JSON formatted output
- Helper functions

### 5. **ngo-api-tests.ps1** (Windows PowerShell)
Automated PowerShell script for Windows:
- Colored output for easy reading
- Auto-authentication
- 13 test scenarios
- Error handling examples
- Same functionality as bash script

## Quick Start

### Option 1: Manual Testing with Curl

1. **Copy a command from CURL_COMMANDS.txt**
2. **Replace placeholders:**
   - `YOUR_NGO_TOKEN` → Your actual token
   - `YOUR_OFFICER_TOKEN` → Officer's token
   - `COMPLAINT_ID` → C09H2 (or actual ID)
   - etc.
3. **Paste into terminal and run**

### Option 2: Automated Testing (Linux/Mac)

```bash
cd /path/to/civic_system
chmod +x ngo-api-tests.sh
./ngo-api-tests.sh
```

### Option 3: Automated Testing (Windows PowerShell)

```powershell
cd C:\path\to\civic_system
.\ngo-api-tests.ps1
```

## API Endpoints Overview

### NGO Endpoints (21 total)

**Complaint Discovery:**
- GET /api/ngo/complaints - View nearby complaints (within 20km)
- GET /api/ngo/complaints/{id} - Get complaint details

**Proposal Management:**
- POST /api/ngo/complaints/proposals/submit - Submit proposal
- GET /api/ngo/complaints/proposals/my-proposals - View own proposals
- GET /api/ngo/complaints/proposals/pending - Filter by PENDING
- GET /api/ngo/complaints/proposals/approved - Filter by APPROVED
- GET /api/ngo/complaints/proposals/rejected - Filter by REJECTED
- GET /api/ngo/complaints/proposals/{id} - Get proposal details

**Solution Submission:**
- POST /api/ngo/complaints/solutions/submit - Upload solution with image
- GET /api/ngo/complaints/solutions/my-solutions - View own solutions
- GET /api/ngo/complaints/solutions/pending - Filter by PENDING
- GET /api/ngo/complaints/solutions/approved - Filter by COMPLETED
- GET /api/ngo/complaints/solutions/rejected - Filter by REJECTED (can resubmit)
- GET /api/ngo/complaints/solutions/{id} - Get solution details

**Officer Management:**
- GET /api/officers/ngo/proposals/complaint/{id} - View all proposals
- GET /api/officers/ngo/proposals/complaint/{id}/approved - View approved only
- POST /api/officers/ngo/proposals/{id}/approve - Approve proposal
- POST /api/officers/ngo/proposals/{id}/reject - Reject proposal
- GET /api/officers/ngo/solutions/complaint/{id} - View all solutions
- POST /api/officers/ngo/solutions/{id}/approve - Approve solution
- POST /api/officers/ngo/solutions/{id}/reject - Reject solution

## Testing Workflow

1. **Setup Phase:**
   ```bash
   # Get authentication tokens
   NGO_TOKEN=$(curl -s -X POST ... | jq -r '.token')
   OFFICER_TOKEN=$(curl -s -X POST ... | jq -r '.token')
   ```

2. **Discovery Phase:**
   ```bash
   # NGO discovers nearby complaints
   curl -X GET /api/ngo/complaints -H "Authorization: Bearer $NGO_TOKEN"
   ```

3. **Proposal Phase:**
   ```bash
   # NGO submits proposal
   curl -X POST /api/ngo/complaints/proposals/submit
   
   # Officer reviews and approves
   curl -X POST /api/officers/ngo/proposals/{id}/approve
   ```

4. **Solution Phase:**
   ```bash
   # NGO uploads solution with image
   curl -X POST /api/ngo/complaints/solutions/submit
   
   # Officer reviews and approves (closes complaint)
   curl -X POST /api/officers/ngo/solutions/{id}/approve
   ```

## Key Features Tested

✓ **Proximity Filtering** - 20km radius calculation
✓ **Dual Approval Process** - Proposal approval + Solution approval
✓ **Image Upload** - Solution images to S3
✓ **Status Tracking** - Complete audit trail
✓ **Resubmission** - NGO can resubmit rejected solutions
✓ **Role-Based Access** - NGO vs Officer endpoints
✓ **Error Handling** - All error scenarios covered
✓ **Pagination** - All list endpoints paginated

## Response Formats

### Success (200 OK)
```json
{
  "proposalId": "C09H2_NGO_PROP_ABC123",
  "complaintId": "C09H2",
  "ngoName": "Environmental NGO",
  "status": "PENDING",
  "createdAt": "2025-01-15T11:00:00Z"
}
```

### Error (400/401/403/404/409)
```json
{
  "status": 409,
  "message": "NGO already has a proposal for this complaint"
}
```

## Troubleshooting

### Common Issues

**Issue: "curl: command not found"**
- Install curl or use Invoke-WebRequest on PowerShell

**Issue: "Unauthorized" (401)**
- Token expired or invalid
- Use correct Bearer format: `Bearer YOUR_TOKEN`

**Issue: "Forbidden" (403)**
- Using NGO token on officer endpoint or vice versa
- Check role-based access

**Issue: "Connection refused"**
- Application not running on localhost:8080
- Check if port is correct

**Issue: CORS error**
- Frontend and backend on different ports
- Check CORS configuration

## Performance Considerations

- **List endpoints** return paginated results (default 20 per page)
- **Nearby complaints** query processes distance in-memory
- **Image uploads** support files up to service limit (S3 configured)
- **All endpoints** cached by Spring Boot when applicable

## Security Notes

- Always use HTTPS in production (not shown in examples)
- Tokens should be kept secret
- Officer-only endpoints require OFFICER role
- NGO endpoints require NGO role
- All requests validated and sanitized
- SQL injection protection via JPA

## Next Steps

1. **Setup Application**
   - Ensure Spring Boot app is running on port 8080
   - Create test NGO and Officer users
   - Ensure database is initialized

2. **Run Tests**
   - Choose a testing method (manual/bash/PowerShell)
   - Follow the workflow examples
   - Verify all endpoints work

3. **Integrate**
   - Use endpoints in your frontend application
   - Implement proper error handling
   - Add loading states for async operations

4. **Monitor**
   - Check application logs for errors
   - Monitor database queries
   - Track API response times

## Additional Resources

- Spring Boot Documentation: https://spring.io/projects/spring-boot
- RESTful API Best Practices: https://restfulapi.net/
- JWT Authentication: https://jwt.io/
- Curl Documentation: https://curl.se/docs/

## Support

For issues or questions:
1. Check the troubleshooting guide
2. Review the NGO_API_TESTING_GUIDE.md
3. Check application logs
4. Verify database connectivity
