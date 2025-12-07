# District Administrator Analytics Module

## Overview
This module provides comprehensive analytics for District Administrators (DA) to monitor and analyze civic complaint system performance across multiple dimensions.

## Architecture

### Components

1. **AnalyticsAsyncConfig** - Thread pool configuration for concurrent query execution
   - Core Pool Size: 18 threads
   - Max Pool Size: 25 threads
   - Dedicated executor for analytics queries

2. **AnalyticsQueryRegistry** - Central registry for all prepared SQL queries
   - 18+ analytical queries
   - Each query mapped to specific graph types
   - Prepared statements for security and performance

3. **AnalyticsQueryExecutor** - Async query execution engine
   - Concurrent execution using CompletableFuture
   - Individual database connections per query
   - Comprehensive error handling
   - Null-safe result mapping

4. **DistrictAnalyticsService** - Business logic layer
   - Orchestrates multiple concurrent queries
   - Combines results into unified response
   - Error aggregation and reporting

5. **DistrictAnalyticsController** - REST API endpoints
   - Secured with DA role requirement
   - Two main endpoints: all queries and single query
   - Input validation and error handling

## API Endpoints

### 1. Get All Analytics
```
GET /api/da/analysis/all
```

**Parameters:**
- `districtId` (required): District ID (Long)
- `startDate` (required): Start date in ISO format (yyyy-MM-dd'T'HH:mm:ss)
- `endDate` (required): End date in ISO format

**Example:**
```bash
curl -X GET "http://localhost:8080/api/da/analysis/all?districtId=1&startDate=2025-11-01T00:00:00&endDate=2025-12-01T23:59:59" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

**Response:**
```json
{
  "status": "SUCCESS",
  "message": "All analytics queries executed successfully",
  "timestamp": "2025-12-02T10:30:00",
  "district_id": 1,
  "start_date": "2025-11-01T00:00:00",
  "end_date": "2025-12-01T23:59:59",
  "execution_time_ms": 3456,
  "queries_executed": 13,
  "data": {
    "district_kpi_metrics": {
      "query_name": "district_kpi_metrics",
      "graph_type": "KPI_DASHBOARD",
      "data": [...],
      "record_count": 1
    },
    "department_performance_comparison": {
      "query_name": "department_performance_comparison",
      "graph_type": "GROUPED_BAR_CHART",
      "data": [...],
      "record_count": 15
    }
    // ... more queries
  },
  "errors": null
}
```

### 2. Get Single Query Analytics
```
GET /api/da/analysis/query/{queryName}
```

**Parameters:**
- `queryName` (path): Name of the query to execute
- `districtId` (required): District ID (Long)
- `startDate` (required): Start date in ISO format
- `endDate` (required): End date in ISO format

**Available Query Names:**
- `district_kpi_metrics` - KPI Dashboard
- `department_performance_comparison` - Grouped Bar Chart
- `block_wise_analysis` - Stacked Bar Chart
- `complaint_category_analysis` - Donut Chart
- `daily_trend_analysis` - Multi-line Chart
- `reopen_analysis` - Heatmap
- `feedback_analysis` - Radar Chart
- `sub_complaint_analysis` - Multi-line Timeline
- `response_time_analysis` - Box & Whisker Plot
- `community_engagement_analysis` - Scatter Bubble
- `staff_workload_analysis` - Gauge Dashboard
- `severity_trend_analysis` - Stacked Area Chart
- `cross_department_comparison` - Radar Comparison

**Example:**
```bash
curl -X GET "http://localhost:8080/api/da/analysis/query/district_kpi_metrics?districtId=1&startDate=2025-11-01T00:00:00&endDate=2025-12-01T23:59:59" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

### 3. Health Check
```
GET /api/da/analysis/health
```

**Example:**
```bash
curl -X GET "http://localhost:8080/api/da/analysis/health" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

## Security

- **Role Required:** `ROLE_DA` (District Administrator)
- **Authentication:** JWT Bearer token
- **Already Configured:** Security configuration is in place in `SecurityConfig.java` (line 47)

```java
.requestMatchers("/api/da/analysis/**").hasRole("DA")
```

## Query Details

### 1. District KPI Metrics
**Graph Type:** KPI Dashboard  
**Metrics:**
- Total complaints, open, resolved, in-progress
- Resolution rate
- Average resolution and assignment hours
- Reopen statistics
- Average feedback rating
- Severity distribution

### 2. Department Performance Comparison
**Graph Type:** Grouped Bar Chart  
**Metrics:**
- Complaints by department
- Resolution rates
- Average resolution time
- Feedback ratings
- Reopen rates
- Community support

### 3. Block-wise Analysis
**Graph Type:** Stacked Bar Chart  
**Metrics:**
- Complaints by block and department
- Resolution rates
- Average resolution time
- Severity scores

### 4. Category-wise Analysis
**Graph Type:** Donut Chart  
**Metrics:**
- Complaints by category/subcategory
- Percentage distribution
- Resolution rates by category
- Severity distribution

### 5. Daily Trend Analysis
**Graph Type:** Multi-line Chart  
**Metrics:**
- Daily complaint volumes
- Cumulative trends
- 7-day moving averages
- Resolution rates over time

### 6. Reopen Analysis
**Graph Type:** Heatmap  
**Metrics:**
- Reopened complaints by department/block
- Reopen rates and reasons
- Time to reopen

### 7. Feedback Analysis
**Graph Type:** Radar Chart  
**Metrics:**
- Average ratings by department
- Feedback distribution (positive/neutral/negative)
- Correlation with resolution time

### 8. Sub-complaint Analysis
**Graph Type:** Multi-line Timeline  
**Metrics:**
- Inter-department collaboration
- Sub-complaint resolution rates
- Assignment and resolution times

### 9. Response Time Analysis
**Graph Type:** Box & Whisker Plot  
**Metrics:**
- Statistical distribution of response times
- SLA compliance
- Median, mean, standard deviation

### 10. Community Engagement Analysis
**Graph Type:** Scatter Bubble  
**Metrics:**
- Supporter and comment counts
- Engagement levels
- Correlation with resolution

### 11. Staff Workload Analysis
**Graph Type:** Gauge Dashboard  
**Metrics:**
- Workload distribution
- Resolution rates per staff
- Severity handling

### 12. Severity Trend Analysis
**Graph Type:** Stacked Area Chart  
**Metrics:**
- Severity trends over time
- Resolution rates by severity
- Severity index

### 13. Cross-department Comparison
**Graph Type:** Radar Comparison  
**Metrics:**
- Multi-dimensional performance scores
- Resolution, efficiency, quality, sustainability scores
- Performance categories

## Error Handling

The module implements comprehensive error handling:

1. **Null Safety:** All queries handle null values gracefully
2. **Connection Management:** Each query uses a separate database connection
3. **Partial Success:** System continues if some queries fail
4. **Error Reporting:** Detailed error information in response
5. **Index Bound Protection:** Safe array/list access
6. **Division by Zero:** NULLIF guards on all divisions

## Response Format

### Success Response
```json
{
  "status": "SUCCESS",
  "message": "...",
  "timestamp": "2025-12-02T10:30:00",
  "district_id": 1,
  "start_date": "...",
  "end_date": "...",
  "execution_time_ms": 3456,
  "queries_executed": 13,
  "data": { ... },
  "errors": null
}
```

### Partial Success Response
```json
{
  "status": "PARTIAL_SUCCESS",
  "message": "11 queries completed, 2 had errors",
  "execution_time_ms": 3456,
  "queries_executed": 13,
  "data": { ... },
  "errors": [
    {
      "query_name": "...",
      "error_message": "...",
      "error_type": "SQLException"
    }
  ]
}
```

### Error Response
```json
{
  "status": "ERROR",
  "message": "Failed to execute analytics: ...",
  "timestamp": "2025-12-02T10:30:00",
  "district_id": 1,
  "execution_time_ms": 100,
  "queries_executed": 0,
  "errors": [
    {
      "query_name": "system",
      "error_message": "...",
      "error_type": "..."
    }
  ]
}
```

## Performance Considerations

1. **Concurrent Execution:** All queries run in parallel using separate threads
2. **Connection Pooling:** Uses Spring Boot's default HikariCP connection pool
3. **Prepared Statements:** All queries use prepared statements for security and performance
4. **Result Streaming:** Results are streamed to avoid memory issues
5. **Timeout Protection:** Thread pool has await termination configured

## Graph Type Mapping

Each query is optimized for specific visualization:

| Query | Graph Type | Use Case |
|-------|------------|----------|
| district_kpi_metrics | KPI Dashboard | Executive overview |
| department_performance_comparison | Grouped Bar Chart | Department comparison |
| block_wise_analysis | Stacked Bar Chart | Geographic analysis |
| complaint_category_analysis | Donut Chart | Category distribution |
| daily_trend_analysis | Multi-line Chart | Trend analysis |
| reopen_analysis | Heatmap | Quality issues |
| feedback_analysis | Radar Chart | Satisfaction tracking |
| sub_complaint_analysis | Multi-line Timeline | Collaboration tracking |
| response_time_analysis | Box & Whisker | SLA monitoring |
| community_engagement_analysis | Scatter Bubble | Engagement patterns |
| staff_workload_analysis | Gauge Dashboard | Resource management |
| severity_trend_analysis | Stacked Area Chart | Priority tracking |
| cross_department_comparison | Radar Comparison | Performance benchmarking |

## Testing

### Manual Testing

1. **Get JWT Token** for a DA user
2. **Test Health Endpoint:**
   ```bash
   curl -X GET "http://localhost:8080/api/da/analysis/health" \
     -H "Authorization: Bearer YOUR_TOKEN"
   ```

3. **Test Single Query:**
   ```bash
   curl -X GET "http://localhost:8080/api/da/analysis/query/district_kpi_metrics?districtId=1&startDate=2025-11-01T00:00:00&endDate=2025-12-01T23:59:59" \
     -H "Authorization: Bearer YOUR_TOKEN"
   ```

4. **Test All Queries:**
   ```bash
   curl -X GET "http://localhost:8080/api/da/analysis/all?districtId=1&startDate=2025-11-01T00:00:00&endDate=2025-12-01T23:59:59" \
     -H "Authorization: Bearer YOUR_TOKEN"
   ```

### Expected Behavior

- ✅ Queries execute in parallel
- ✅ Response time < 5 seconds for all queries
- ✅ Null values handled gracefully
- ✅ Errors reported but don't crash system
- ✅ Valid JSON response structure
- ✅ Graph type metadata included

## Dependencies

No additional dependencies required. Module uses:
- Spring Boot Starter Web (already present)
- Spring Boot Starter Data JPA (already present)
- Spring Boot Starter Security (already present)
- PostgreSQL Driver (already present)
- Lombok (already present)

## Configuration

Update `application.properties` or `application.yml` if needed:

```properties
# Thread pool is auto-configured in AnalyticsAsyncConfig
# No additional configuration needed

# Ensure database connection pool has enough connections
spring.datasource.hikari.maximum-pool-size=20
```

## Troubleshooting

### Issue: Timeout errors
**Solution:** Increase thread pool timeout in `AnalyticsAsyncConfig`

### Issue: Connection exhaustion
**Solution:** Increase HikariCP max pool size

### Issue: Out of memory
**Solution:** Process results in batches or limit date ranges

### Issue: Prepared statement not found
**Solution:** Check PostgreSQL supports prepared statements and verify syntax

## Future Enhancements

- [ ] Add caching layer (Redis) for frequently accessed analytics
- [ ] Implement query result pagination
- [ ] Add export functionality (CSV, Excel, PDF)
- [ ] Implement real-time WebSocket updates
- [ ] Add query scheduling and automated reports
- [ ] Implement remaining complex queries (queries 14-18)

## Support

For issues or questions, contact the development team or file an issue in the project repository.
