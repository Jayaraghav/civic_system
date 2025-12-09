# Text Complaint Module

## Overview
The Text Complaint module provides a simple endpoint for users to raise complaints using only text description and location, without requiring image uploads. This module is designed to handle text-based complaints and integrate them seamlessly with the existing complaint management system.

## Features
- Simple text-based complaint submission
- Optional category and subcategory selection
- Automatic ML-based department routing
- Integration with existing complaint workflow
- JWT authentication and authorization
- Same access patterns as regular complaints

## API Endpoint

### POST /api/text-complaints
Raises a new text-based complaint.

**Authentication:** Requires `USER` role
**Content-Type:** `application/json`

#### Request Body
```json
{
    "description": "There is a pothole on Main Street that needs immediate attention",
    "latitude": 28.6139,
    "longitude": 77.2090,
    "block": "Block A",
    "district": "District XYZ",
    "category": "ROADS",  // Optional
    "subcategory": "POTHOLES"  // Optional
}
```

#### Response
```json
{
    "complaintId": "C09H2",
    "description": "There is a pothole on Main Street that needs immediate attention",
    "block": "Block A",
    "district": "District XYZ",
    "status": "OPEN",
    "createdAt": "2024-12-09T10:30:00Z",
    "message": "Text complaint successfully raised and being processed"
}
```

## Usage Example

### cURL
```bash
curl -X POST http://localhost:8080/api/text-complaints \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <JWT_TOKEN>" \
  -d '{
    "description": "Street light not working on Park Avenue",
    "latitude": 28.6139,
    "longitude": 77.2090,
    "block": "Block B",
    "district": "District ABC",
    "category": "STREET_LIGHTS",
    "subcategory": "NOT_WORKING"
  }'
```

### JavaScript (Fetch API)
```javascript
fetch('/api/text-complaints', {
    method: 'POST',
    headers: {
        'Content-Type': 'application/json',
        'Authorization': `Bearer ${token}`
    },
    body: JSON.stringify({
        description: 'Garbage not collected for 3 days',
        latitude: 28.6139,
        longitude: 77.2090,
        block: 'Block C',
        district: 'District DEF',
        category: 'GARBAGE',
        subcategory: 'UNCOLLECTED_GARBAGE'
    })
})
.then(response => response.json())
.then(data => console.log(data));
```

## Validation Rules
- `description`: Required, cannot be empty
- `latitude`: Required, must be a valid number
- `longitude`: Required, must be a valid number
- `block`: Required, cannot be empty
- `district`: Required, cannot be empty
- `category`: Optional, must be valid Category enum if provided
- `subcategory`: Optional, must be valid SubCategory enum if provided

## Categories and Subcategories
Available categories:
- `ROADS`: POTHOLES, OBSTACLES, CRACKS, WATERLOGGING, ROADS_OTHERS
- `STREET_LIGHTS`: NOT_WORKING, FLICKERING, BROKEN_POLE, WIRES_EXPOSED, STREET_LIGHTS_OTHERS
- `GARBAGE`: UNCOLLECTED_GARBAGE, OVERFLOWING_BINS, ILLEGAL_DUMP, DEAD_ANIMALS, GARBAGE_OTHERS
- `WATER_SUPPLY`: NO_WATER_SUPPLY, BROKEN_PIPELINE, CONTAMINATED_WATER, WATER_SUPPLY_OTHERS
- `DRAINAGE`: BLOCKED_DRAINS, OPEN_SEWAGE, BAD_ODOR, OVERFLOWING_MANHOLES, DRAINAGE_OTHERS
- `PUBLIC_SAFETY`: ELECTRICAL_HAZARD, DAMAGED_PUBLIC_PROPERTY, PUBLIC_SAFETY_OTHERS
- `PARKS_PUBLIC_SPACES`: UNCLEAN_PARKS, DAMAGED_EQUIPMENT, OVERGROWN_VEGETATION, PARKS_PUBLIC_SPACES_OTHERS
- `POLLUTION`: BURNING_WASTE, DUST_SMOKE_ISSUES, POLLUTION_OTHERS

## Integration with Existing System
Once a text complaint is created:
1. It becomes a regular `Complaint` entity in the database
2. It follows the same workflow as image-based complaints
3. It can be fetched using existing complaint endpoints
4. All existing features work: assignment, status updates, feedback, etc.
5. Block admins, department officers, and field workers can manage it normally

## Architecture
- **Controller**: `TextComplaintController` - Handles HTTP requests
- **Service**: `TextComplaintService` - Business logic for text complaint creation
- **DTOs**: `TextComplaintRequest`, `TextComplaintResponse` - Data transfer objects
- **Integration**: Uses existing complaint entities and repositories

## Notes
- Text complaints are assigned a placeholder image URL since images are required in the complaint entity
- User must provide exact latitude and longitude coordinates for the complaint location
- ML service is used for automatic department routing
- All existing complaint management features work with text complaints