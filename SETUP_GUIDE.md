# Quick Setup Guide - Sub-Complaint Module

## Prerequisites
- PostgreSQL database running
- Java 17+ installed
- Maven installed
- Application already configured with database credentials

## Step-by-Step Setup

### 1. Run Database Migration

Connect to your PostgreSQL database and execute the migration script:

```bash
# Option 1: Using psql command line
psql -U your_username -d civicapp_db -f src/main/resources/db/migration/V1__create_sub_complaint_tables.sql

# Option 2: Using a database client (pgAdmin, DBeaver, etc.)
# Simply open and execute the SQL file: src/main/resources/db/migration/V1__create_sub_complaint_tables.sql
```

### 2. Update complaint_cycle Constraint

Execute this SQL to add new action types to the check constraint:

```sql
ALTER TABLE complaint_cycle DROP CONSTRAINT IF EXISTS complaint_cycle_action_type_check;

ALTER TABLE complaint_cycle ADD CONSTRAINT complaint_cycle_action_type_check 
  CHECK (action_type IN (
    'CREATED', 'ML_VALIDATED', 'ML_REJECTED', 'ROUTED_TO_BA', 
    'ROUTED_TO_DEPARTMENT', 'ASSIGNED', 'WORKER_RESOLVED', 'WORKER_REJECTED', 
    'OFFICER_APPROVED', 'OFFICER_REJECTED', 'USER_REOPEN', 'BA_DECISION_APPROVE', 
    'BA_DECISION_REJECT', 'FEEDBACK_SUBMITTED', 'COMMUNITY_SUPPORT_TOGGLED', 
    'COMMUNITY_COMMENT_ADDED', 'BA_REJECT_REOPEN', 'BA_ROUTED_REOPEN', 'BA_ROUTED_ML',
    'SUB_COMPLAINT_CREATED', 'SUB_COMPLAINT_ASSIGNED', 
    'SUB_COMPLAINT_RESOLVED', 'SUB_COMPLAINT_CLOSED'
  ));
```

### 3. Verify Database Tables

Check that the tables were created successfully:

```sql
-- Check sub_complaint table
\d sub_complaint

-- Check sub_complaint_assignment table
\d sub_complaint_assignment

-- Verify indexes
\di sub_complaint*

-- Check row counts (should be 0 initially)
SELECT COUNT(*) FROM sub_complaint;
SELECT COUNT(*) FROM sub_complaint_assignment;
```

### 4. Build the Application

```bash
# Clean and build
mvn clean package

# Or if you want to skip tests
mvn clean package -DskipTests
```

### 5. Run the Application

```bash
# Option 1: Using Maven
mvn spring-boot:run

# Option 2: Using JAR
java -jar target/civic-0.0.1-SNAPSHOT.jar
```

### 6. Test the API

Once the application is running, test the endpoints:

#### Test 1: Get Available Departments
```bash
# Replace <token> with your JWT token
curl -X GET http://localhost:8080/api/sub-complaints/available-departments \
  -H "Authorization: Bearer <token>" \
  -H "Content-Type: application/json"
```

Expected: List of departments in the officer's block (excluding their own)

#### Test 2: Create Sub-Complaint
```bash
# Replace <token> with your JWT token
# Replace complaint_id and department_ids with actual values
curl -X POST http://localhost:8080/api/sub-complaints \
  -H "Authorization: Bearer <token>" \
  -H "Content-Type: application/json" \
  -d '{
    "complaintId": 1,
    "assignments": [
      {
        "departmentId": 2,
        "note": "Need help with water supply infrastructure in this area"
      }
    ]
  }'
```

Expected: 201 Created with sub-complaint details

#### Test 3: Get Sub-Complaints by Parent
```bash
# Replace <token> and <complaint_id> with actual values
curl -X GET http://localhost:8080/api/sub-complaints/by-parent/1 \
  -H "Authorization: Bearer <token>" \
  -H "Content-Type: application/json"
```

Expected: Array of sub-complaints for that complaint

## Verification Checklist

- [ ] Database tables created successfully
- [ ] complaint_cycle constraint updated
- [ ] Application builds without errors
- [ ] Application starts successfully
- [ ] GET /available-departments returns departments
- [ ] POST /sub-complaints creates sub-complaint
- [ ] Sub-complaint ID follows format: `{parent_id}_SUB_COM_{dept_id}`
- [ ] complaint_cycle has SUB_COMPLAINT_CREATED entry
- [ ] Query endpoints return expected data

## Troubleshooting

### Problem: Database connection error
**Solution**: Check `application.properties` for correct database credentials

### Problem: Table already exists error
**Solution**: Tables were already created, skip migration step

### Problem: Constraint violation on action_type
**Solution**: Make sure you updated the complaint_cycle constraint (Step 2)

### Problem: 401 Unauthorized on API calls
**Solution**: Ensure you're using a valid JWT token in Authorization header

### Problem: 403 Forbidden on API calls
**Solution**: Ensure the user has OFFICER or WORKER role

### Problem: Staff not found error
**Solution**: Ensure the authenticated user has a corresponding entry in the staff table

### Problem: Department not found in block
**Solution**: Ensure departments are properly set up with block associations

## Configuration

No additional configuration required. The module uses existing application settings:

- Database connection from `application.properties`
- Security configuration from existing security setup
- Logging configuration from existing setup

## Next Steps

After successful setup:

1. **Test with Real Data**: Create test complaints and departments
2. **Test User Flow**: Login as officer and test complete workflow
3. **Monitor Logs**: Check application logs for any warnings/errors
4. **Review Documentation**: Read the comprehensive README in the subcomplaint package
5. **Plan Enhancements**: Consider implementing status update APIs next

## Support Files

- **Detailed Documentation**: `src/main/java/com/visioners/civic/subcomplaint/README.md`
- **Implementation Summary**: `IMPLEMENTATION_SUMMARY.md` (in project root)
- **Migration Script**: `src/main/resources/db/migration/V1__create_sub_complaint_tables.sql`

## API Documentation

For detailed API documentation including request/response examples, see:
`src/main/java/com/visioners/civic/subcomplaint/README.md`

---

**Installation Complete!** 🎉

The Sub-Complaint module is now ready to use. Officers can request help from other departments when handling complaints.
