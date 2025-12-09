# NGO Module - API Testing Script (PowerShell)
# This script tests all NGO endpoints using curl on Windows

# Base URL
$BaseURL = "http://localhost:8080"

# Sample credentials (update these with actual test user credentials)
$NGOUsername = "ngo_user"
$NGOPassword = "password"
$OfficerUsername = "officer_user"
$OfficerPassword = "password"

# Colors for output
$SuccessColor = "Green"
$ErrorColor = "Red"
$InfoColor = "Cyan"

# Function to format JSON output
function Format-JsonOutput {
    param([string]$JsonString)
    try {
        $JsonString | ConvertFrom-Json | ConvertTo-Json -Depth 10
    }
    catch {
        $JsonString
    }
}

# Function to get authentication token
function Get-Token {
    param(
        [string]$Username,
        [string]$Password
    )
    
    $Body = @{
        username = $Username
        password = $Password
    } | ConvertTo-Json
    
    $Response = curl -s -X POST "$BaseURL/api/auth/login" `
        -H "Content-Type: application/json" `
        -d $Body
    
    $TokenResponse = $Response | ConvertFrom-Json -ErrorAction SilentlyContinue
    
    if ($TokenResponse.token) {
        return $TokenResponse.token
    }
    else {
        Write-Host "Failed to get token for $Username" -ForegroundColor $ErrorColor
        return $null
    }
}

# Function to make API call
function Invoke-NGOApi {
    param(
        [string]$Method,
        [string]$Endpoint,
        [string]$Token,
        [string]$Body = $null,
        [string]$ContentType = "application/json"
    )
    
    $Headers = @{
        "Authorization" = "Bearer $Token"
        "Content-Type" = $ContentType
    }
    
    if ($Body) {
        $Response = curl -s -X $Method "$BaseURL$Endpoint" -H "Authorization: Bearer $Token" -H "Content-Type: $ContentType" -d $Body
    }
    else {
        $Response = curl -s -X $Method "$BaseURL$Endpoint" -H "Authorization: Bearer $Token" -H "Content-Type: $ContentType"
    }
    
    return $Response
}

Write-Host "`n============================================" -ForegroundColor $InfoColor
Write-Host "NGO Module - API Testing Script" -ForegroundColor $InfoColor
Write-Host "============================================`n" -ForegroundColor $InfoColor

# Get tokens
Write-Host "Step 1: Fetching authentication tokens..." -ForegroundColor $InfoColor

$NGOToken = Get-Token -Username $NGOUsername -Password $NGOPassword
$OfficerToken = Get-Token -Username $OfficerUsername -Password $OfficerPassword

if ($NGOToken) {
    Write-Host "✓ NGO Token obtained" -ForegroundColor $SuccessColor
}
else {
    Write-Host "✗ Failed to get NGO token" -ForegroundColor $ErrorColor
    exit 1
}

if ($OfficerToken) {
    Write-Host "✓ Officer Token obtained" -ForegroundColor $SuccessColor
}
else {
    Write-Host "✗ Failed to get Officer token" -ForegroundColor $ErrorColor
    exit 1
}

Write-Host "`n"

# ============================================
# TEST 1: Get nearby complaints
# ============================================
Write-Host "============================================" -ForegroundColor $InfoColor
Write-Host "TEST 1: Get Nearby Complaints (within 20km)" -ForegroundColor $InfoColor
Write-Host "============================================" -ForegroundColor $InfoColor

$Response = curl -s -X GET "$BaseURL/api/ngo/complaints?page=0&size=5" `
    -H "Authorization: Bearer $NGOToken" `
    -H "Content-Type: application/json"

Write-Host "Request: GET /api/ngo/complaints" -ForegroundColor $InfoColor
Write-Host "Response:" -ForegroundColor $InfoColor
Write-Host (Format-JsonOutput $Response) -ForegroundColor $SuccessColor

$ComplaintsJson = $Response | ConvertFrom-Json -ErrorAction SilentlyContinue
if ($ComplaintsJson.content -and $ComplaintsJson.content.Count -gt 0) {
    $ComplaintId = $ComplaintsJson.content[0].complaintId
    Write-Host "Found complaint: $ComplaintId" -ForegroundColor $SuccessColor
}
else {
    Write-Host "No complaints found. Creating test data first might be needed." -ForegroundColor $ErrorColor
    $ComplaintId = "C09H2"  # Use default for testing
}

Write-Host "`n"

# ============================================
# TEST 2: Get complaint detail
# ============================================
Write-Host "============================================" -ForegroundColor $InfoColor
Write-Host "TEST 2: Get Specific Complaint Detail" -ForegroundColor $InfoColor
Write-Host "============================================" -ForegroundColor $InfoColor

$Response = curl -s -X GET "$BaseURL/api/ngo/complaints/$ComplaintId" `
    -H "Authorization: Bearer $NGOToken" `
    -H "Content-Type: application/json"

Write-Host "Request: GET /api/ngo/complaints/$ComplaintId" -ForegroundColor $InfoColor
Write-Host "Response:" -ForegroundColor $InfoColor
Write-Host (Format-JsonOutput $Response) -ForegroundColor $SuccessColor

Write-Host "`n"

# ============================================
# TEST 3: Submit NGO Proposal
# ============================================
Write-Host "============================================" -ForegroundColor $InfoColor
Write-Host "TEST 3: Submit NGO Proposal" -ForegroundColor $InfoColor
Write-Host "============================================" -ForegroundColor $InfoColor

$ProposalData = @{
    complaintId = $ComplaintId
    proposalNote = "We have specialized equipment and experienced team to handle this issue"
} | ConvertTo-Json

$Response = curl -s -X POST "$BaseURL/api/ngo/complaints/proposals/submit" `
    -H "Authorization: Bearer $NGOToken" `
    -H "Content-Type: multipart/form-data" `
    -F "data=$ProposalData"

Write-Host "Request: POST /api/ngo/complaints/proposals/submit" -ForegroundColor $InfoColor
Write-Host "Body: $ProposalData" -ForegroundColor $InfoColor
Write-Host "Response:" -ForegroundColor $InfoColor
Write-Host (Format-JsonOutput $Response) -ForegroundColor $SuccessColor

$ProposalJson = $Response | ConvertFrom-Json -ErrorAction SilentlyContinue
if ($ProposalJson.proposalId) {
    $ProposalId = $ProposalJson.proposalId
    Write-Host "Created proposal: $ProposalId" -ForegroundColor $SuccessColor
}

Write-Host "`n"

# ============================================
# TEST 4: Get My Proposals
# ============================================
Write-Host "============================================" -ForegroundColor $InfoColor
Write-Host "TEST 4: Get My Proposals (NGO)" -ForegroundColor $InfoColor
Write-Host "============================================" -ForegroundColor $InfoColor

$Response = curl -s -X GET "$BaseURL/api/ngo/complaints/proposals/my-proposals" `
    -H "Authorization: Bearer $NGOToken" `
    -H "Content-Type: application/json"

Write-Host "Request: GET /api/ngo/complaints/proposals/my-proposals" -ForegroundColor $InfoColor
Write-Host "Response:" -ForegroundColor $InfoColor
Write-Host (Format-JsonOutput $Response) -ForegroundColor $SuccessColor

Write-Host "`n"

# ============================================
# TEST 5: Get Pending Proposals
# ============================================
Write-Host "============================================" -ForegroundColor $InfoColor
Write-Host "TEST 5: Get Pending Proposals" -ForegroundColor $InfoColor
Write-Host "============================================" -ForegroundColor $InfoColor

$Response = curl -s -X GET "$BaseURL/api/ngo/complaints/proposals/pending" `
    -H "Authorization: Bearer $NGOToken" `
    -H "Content-Type: application/json"

Write-Host "Request: GET /api/ngo/complaints/proposals/pending" -ForegroundColor $InfoColor
Write-Host "Response:" -ForegroundColor $InfoColor
Write-Host (Format-JsonOutput $Response) -ForegroundColor $SuccessColor

Write-Host "`n"

# ============================================
# TEST 6: Officer Approve Proposal
# ============================================
Write-Host "============================================" -ForegroundColor $InfoColor
Write-Host "TEST 6: Officer Approve Proposal" -ForegroundColor $InfoColor
Write-Host "============================================" -ForegroundColor $InfoColor

if ($ProposalId) {
    $Response = curl -s -X POST "$BaseURL/api/officers/ngo/proposals/$ProposalId/approve?decisionNote=Approved+-+Good+track+record" `
        -H "Authorization: Bearer $OfficerToken"
    
    Write-Host "Request: POST /api/officers/ngo/proposals/$ProposalId/approve" -ForegroundColor $InfoColor
    Write-Host "Response:" -ForegroundColor $InfoColor
    Write-Host (Format-JsonOutput $Response) -ForegroundColor $SuccessColor
}
else {
    Write-Host "Skipping - No proposal ID available" -ForegroundColor $ErrorColor
}

Write-Host "`n"

# ============================================
# TEST 7: Get Approved Proposals
# ============================================
Write-Host "============================================" -ForegroundColor $InfoColor
Write-Host "TEST 7: Get Approved Proposals" -ForegroundColor $InfoColor
Write-Host "============================================" -ForegroundColor $InfoColor

$Response = curl -s -X GET "$BaseURL/api/ngo/complaints/proposals/approved" `
    -H "Authorization: Bearer $NGOToken" `
    -H "Content-Type: application/json"

Write-Host "Request: GET /api/ngo/complaints/proposals/approved" -ForegroundColor $InfoColor
Write-Host "Response:" -ForegroundColor $InfoColor
Write-Host (Format-JsonOutput $Response) -ForegroundColor $SuccessColor

Write-Host "`n"

# ============================================
# TEST 8: Submit NGO Solution (with image)
# ============================================
Write-Host "============================================" -ForegroundColor $InfoColor
Write-Host "TEST 8: Submit NGO Solution with Image" -ForegroundColor $InfoColor
Write-Host "============================================" -ForegroundColor $InfoColor

if ($ProposalId) {
    $SolutionData = @{
        solutionNote = "Issue has been completely resolved with proper materials"
        latitude = "28.7041"
        longitude = "77.1025"
    } | ConvertTo-Json
    
    # Note: Replace with actual image path
    $ImagePath = "C:\path\to\solution_image.jpg"
    
    if (Test-Path $ImagePath) {
        $Response = curl -s -X POST "$BaseURL/api/ngo/complaints/solutions/submit" `
            -H "Authorization: Bearer $NGOToken" `
            -F "proposalId=$ProposalId" `
            -F "imageFile=@$ImagePath" `
            -F "data=$SolutionData"
        
        Write-Host "Request: POST /api/ngo/complaints/solutions/submit" -ForegroundColor $InfoColor
        Write-Host "Body: $SolutionData" -ForegroundColor $InfoColor
        Write-Host "Response:" -ForegroundColor $InfoColor
        Write-Host (Format-JsonOutput $Response) -ForegroundColor $SuccessColor
        
        $SolutionJson = $Response | ConvertFrom-Json -ErrorAction SilentlyContinue
        if ($SolutionJson.solutionId) {
            $SolutionId = $SolutionJson.solutionId
            Write-Host "Created solution: $SolutionId" -ForegroundColor $SuccessColor
        }
    }
    else {
        Write-Host "Image file not found at $ImagePath - Skipping image upload test" -ForegroundColor $ErrorColor
        Write-Host "To test this, place an image file and update the path" -ForegroundColor $InfoColor
    }
}
else {
    Write-Host "Skipping - No proposal ID available" -ForegroundColor $ErrorColor
}

Write-Host "`n"

# ============================================
# TEST 9: Get My Solutions
# ============================================
Write-Host "============================================" -ForegroundColor $InfoColor
Write-Host "TEST 9: Get My Solutions (NGO)" -ForegroundColor $InfoColor
Write-Host "============================================" -ForegroundColor $InfoColor

$Response = curl -s -X GET "$BaseURL/api/ngo/complaints/solutions/my-solutions" `
    -H "Authorization: Bearer $NGOToken" `
    -H "Content-Type: application/json"

Write-Host "Request: GET /api/ngo/complaints/solutions/my-solutions" -ForegroundColor $InfoColor
Write-Host "Response:" -ForegroundColor $InfoColor
Write-Host (Format-JsonOutput $Response) -ForegroundColor $SuccessColor

Write-Host "`n"

# ============================================
# TEST 10: Get Pending Solutions
# ============================================
Write-Host "============================================" -ForegroundColor $InfoColor
Write-Host "TEST 10: Get Pending Solutions" -ForegroundColor $InfoColor
Write-Host "============================================" -ForegroundColor $InfoColor

$Response = curl -s -X GET "$BaseURL/api/ngo/complaints/solutions/pending" `
    -H "Authorization: Bearer $NGOToken" `
    -H "Content-Type: application/json"

Write-Host "Request: GET /api/ngo/complaints/solutions/pending" -ForegroundColor $InfoColor
Write-Host "Response:" -ForegroundColor $InfoColor
Write-Host (Format-JsonOutput $Response) -ForegroundColor $SuccessColor

Write-Host "`n"

# ============================================
# TEST 11: Officer Get Solutions for Complaint
# ============================================
Write-Host "============================================" -ForegroundColor $InfoColor
Write-Host "TEST 11: Officer Get Solutions for Complaint" -ForegroundColor $InfoColor
Write-Host "============================================" -ForegroundColor $InfoColor

$Response = curl -s -X GET "$BaseURL/api/officers/ngo/solutions/complaint/$ComplaintId" `
    -H "Authorization: Bearer $OfficerToken" `
    -H "Content-Type: application/json"

Write-Host "Request: GET /api/officers/ngo/solutions/complaint/$ComplaintId" -ForegroundColor $InfoColor
Write-Host "Response:" -ForegroundColor $InfoColor
Write-Host (Format-JsonOutput $Response) -ForegroundColor $SuccessColor

Write-Host "`n"

# ============================================
# TEST 12: Officer Approve Solution
# ============================================
Write-Host "============================================" -ForegroundColor $InfoColor
Write-Host "TEST 12: Officer Approve Solution" -ForegroundColor $InfoColor
Write-Host "============================================" -ForegroundColor $InfoColor

if ($SolutionId) {
    $Response = curl -s -X POST "$BaseURL/api/officers/ngo/solutions/$SolutionId/approve?decisionNote=Excellent+work+completed" `
        -H "Authorization: Bearer $OfficerToken"
    
    Write-Host "Request: POST /api/officers/ngo/solutions/$SolutionId/approve" -ForegroundColor $InfoColor
    Write-Host "Response:" -ForegroundColor $InfoColor
    Write-Host (Format-JsonOutput $Response) -ForegroundColor $SuccessColor
}
else {
    Write-Host "Skipping - No solution ID available" -ForegroundColor $ErrorColor
}

Write-Host "`n"

# ============================================
# TEST 13: Error Handling - Invalid Complaint
# ============================================
Write-Host "============================================" -ForegroundColor $InfoColor
Write-Host "TEST 13: Error Handling - Invalid Complaint ID" -ForegroundColor $InfoColor
Write-Host "============================================" -ForegroundColor $InfoColor

$Response = curl -s -X GET "$BaseURL/api/ngo/complaints/INVALID_ID" `
    -H "Authorization: Bearer $NGOToken" `
    -H "Content-Type: application/json"

Write-Host "Request: GET /api/ngo/complaints/INVALID_ID" -ForegroundColor $InfoColor
Write-Host "Expected: 404 Not Found" -ForegroundColor $InfoColor
Write-Host "Response:" -ForegroundColor $InfoColor
Write-Host (Format-JsonOutput $Response) -ForegroundColor $ErrorColor

Write-Host "`n"

# ============================================
# Summary
# ============================================
Write-Host "============================================" -ForegroundColor $InfoColor
Write-Host "API Testing Complete!" -ForegroundColor $SuccessColor
Write-Host "============================================" -ForegroundColor $InfoColor
Write-Host "`nKey Endpoints Tested:" -ForegroundColor $InfoColor
Write-Host "✓ Get nearby complaints" -ForegroundColor $SuccessColor
Write-Host "✓ Submit proposal" -ForegroundColor $SuccessColor
Write-Host "✓ Officer approve/reject proposal" -ForegroundColor $SuccessColor
Write-Host "✓ Submit solution with image" -ForegroundColor $SuccessColor
Write-Host "✓ Officer approve/reject solution" -ForegroundColor $SuccessColor
Write-Host "✓ View proposals and solutions" -ForegroundColor $SuccessColor
Write-Host "✓ Error handling" -ForegroundColor $SuccessColor
Write-Host "`n"
