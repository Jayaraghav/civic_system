# Report Generation Module

## Overview
This module provides comprehensive PDF report generation functionality for Block Admins and District Admins using JasperReports. Reports include detailed analytics, charts, and professional formatting.

## API Endpoints

### 1. Block Admin Report Generation
**Endpoint:** `GET /api/block-admin/generate-report`

**Query Parameters:**
- `startDate` (required): Start date in ISO DateTime format (e.g., `2024-01-01T00:00:00`)
- `endDate` (required): End date in ISO DateTime format (e.g., `2024-12-31T23:59:59`)

**Authorization:** Requires `BLOCK_ADMIN` role

**Response:** PDF file download

**Example:**
```
GET /api/block-admin/generate-report?startDate=2024-01-01T00:00:00&endDate=2024-12-31T23:59:59
```

### 2. District Admin Report Generation
**Endpoint:** `GET /api/da/generate-report`

**Query Parameters:**
- `startDate` (required): Start date in ISO DateTime format
- `endDate` (required): End date in ISO DateTime format

**Authorization:** Requires `DA` role

**Response:** PDF file download

**Example:**
```
GET /api/da/generate-report?startDate=2024-01-01T00:00:00&endDate=2024-12-31T23:59:59
```

## Architecture

### Components

#### 1. DTOs (`com.visioners.civic.report.dto`)
- `ReportRequestDTO`: Request validation
- `ReportDataDTO`: Main report data structure
- `ChartDataDTO`: Chart data representation

#### 2. Services (`com.visioners.civic.report.service`)
- `ReportGenerationService`: Main orchestration service
- `BlockReportService`: Block-level report data aggregation
- `DistrictReportService`: District-level report data aggregation

#### 3. Controllers (`com.visioners.civic.report.controller`)
- `BlockAdminReportController`: Block admin endpoints
- `DistrictAdminReportController`: District admin endpoints

#### 4. Utilities (`com.visioners.civic.report.util`)
- `JasperReportGenerator`: PDF generation using JasperReports

### Report Templates
Located in `src/main/resources/reports/`:
- `block_report_template.jrxml`: Block admin report template
- `district_report_template.jrxml`: District admin report template

## Features

### Block Admin Report Includes:
- **Executive Summary**: Total, resolved, pending complaints, completion rate
- **Category-wise Performance**: Breakdown by complaint categories
- **Department Performance**: Resolution times and efficiency metrics
- **Staff Performance**: Individual staff member statistics
- **Complaint Trends**: Time-based analysis
- **Feedback Analysis**: Citizen satisfaction ratings
- **Predictive Indicators**: Performance forecasts

### District Admin Report Includes:
- **District Overview**: Aggregated statistics across all blocks
- **Block-wise Distribution**: Comparison across blocks
- **Category Performance**: District-wide category analysis
- **Temporal Trends**: Time-series patterns
- **Resource Utilization**: Efficiency metrics
- **Strategic Recommendations**: Data-driven insights

## Data Flow

1. **Authentication**: User is authenticated via JWT token
2. **Authorization**: Role-based access control (BLOCK_ADMIN or DA)
3. **User Resolution**: Extract user details from `UserPrincipal`
4. **Staff Lookup**: Retrieve staff record using `StaffService.getStaff()`
5. **Location Extraction**: Get block ID or district ID from staff record
6. **Data Aggregation**: Fetch analytics data using existing services:
   - Block: `DataAnalysisService.getComprehensiveAnalysis()`
   - District: `DistrictAnalyticsService.executeAllAnalytics()`
7. **Report Generation**: Compile data into JasperReports template
8. **PDF Export**: Return PDF as downloadable file

## Dependencies

### Maven Dependencies (in pom.xml)
```xml
<!-- JasperReports Core -->
<dependency>
    <groupId>net.sf.jasperreports</groupId>
    <artifactId>jasperreports</artifactId>
    <version>6.21.3</version>
</dependency>

<!-- JasperReports Fonts -->
<dependency>
    <groupId>net.sf.jasperreports</groupId>
    <artifactId>jasperreports-fonts</artifactId>
    <version>6.21.3</version>
</dependency>

<!-- JasperReports Functions -->
<dependency>
    <groupId>net.sf.jasperreports</groupId>
    <artifactId>jasperreports-functions</artifactId>
    <version>6.21.3</version>
</dependency>

<!-- JFreeChart for Charts -->
<dependency>
    <groupId>org.jfree</groupId>
    <artifactId>jfreechart</artifactId>
    <version>1.5.4</version>
</dependency>
```

## Usage Examples

### Frontend Integration (JavaScript)

```javascript
// Block Admin Report
async function downloadBlockReport(startDate, endDate) {
    const response = await fetch(
        `/api/block-admin/generate-report?startDate=${startDate}&endDate=${endDate}`,
        {
            headers: {
                'Authorization': `Bearer ${jwtToken}`
            }
        }
    );
    
    if (response.ok) {
        const blob = await response.blob();
        const url = window.URL.createObjectURL(blob);
        const a = document.createElement('a');
        a.href = url;
        a.download = `block_report_${Date.now()}.pdf`;
        a.click();
    }
}

// District Admin Report
async function downloadDistrictReport(startDate, endDate) {
    const response = await fetch(
        `/api/da/generate-report?startDate=${startDate}&endDate=${endDate}`,
        {
            headers: {
                'Authorization': `Bearer ${jwtToken}`
            }
        }
    );
    
    if (response.ok) {
        const blob = await response.blob();
        const url = window.URL.createObjectURL(blob);
        const a = document.createElement('a');
        a.href = url;
        a.download = `district_report_${Date.now()}.pdf`;
        a.click();
    }
}
```

### cURL Examples

```bash
# Block Admin Report
curl -X GET "http://localhost:8080/api/block-admin/generate-report?startDate=2024-01-01T00:00:00&endDate=2024-12-31T23:59:59" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  --output block_report.pdf

# District Admin Report
curl -X GET "http://localhost:8080/api/da/generate-report?startDate=2024-01-01T00:00:00&endDate=2024-12-31T23:59:59" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  --output district_report.pdf
```

## Error Handling

The API returns appropriate HTTP status codes:
- `200 OK`: Report generated successfully
- `400 Bad Request`: Invalid date range (start date after end date)
- `401 Unauthorized`: Missing or invalid JWT token
- `403 Forbidden`: User doesn't have required role
- `500 Internal Server Error`: Report generation failed

## Customization

### Adding New Metrics
1. Update the respective DTO (`ReportDataDTO`)
2. Modify service to include new data (`BlockReportService` or `DistrictReportService`)
3. Update JRXML template to display new metrics
4. Add parameters to `JasperReportGenerator`

### Modifying Report Layout
Edit the JRXML files in `src/main/resources/reports/`:
- Adjust bands (title, pageHeader, detail, pageFooter)
- Modify styles and colors
- Add/remove sections
- Configure chart types and positions

### Adding Charts
JasperReports supports various chart types:
- Bar charts
- Pie charts
- Line charts
- Area charts
- Stacked bar charts

Charts can be embedded directly in JRXML using chart components.

## Performance Considerations

- Reports are generated synchronously; consider implementing async processing for large datasets
- Query execution is optimized through concurrent processing in analytics services
- PDF generation is memory-intensive; monitor heap usage for large reports
- Consider caching frequently requested reports
- Implement rate limiting to prevent abuse

## Security

- Role-based access control enforced at controller level
- User can only generate reports for their assigned block/district
- No sensitive information exposure in error messages
- JWT token validation on every request

## Future Enhancements

- [ ] Email delivery of reports
- [ ] Scheduled report generation
- [ ] Report templates customization via UI
- [ ] Export to additional formats (Excel, CSV)
- [ ] Report history and archival
- [ ] Interactive charts in reports
- [ ] Multi-language support
- [ ] Custom date range presets (last month, quarter, year)
