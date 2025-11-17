# API Testing Guide - Postman Collection

This guide provides curl commands to test all CRUD endpoints. You can use these in Postman, Thunder Client, or directly in terminal.

## Base URL
```
http://localhost:8080/api/employees
```

## 1. Create Employee (POST)

### Request
```bash
curl -X POST http://localhost:8080/api/employees \
  -H "Content-Type: application/json" \
  -d '{
    "firstName": "John",
    "lastName": "Doe",
    "email": "john@example.com",
    "department": "IT",
    "salary": 50000.0
  }'
```

### Response (201 Created)
```json
{
  "id": 1,
  "firstName": "John",
  "lastName": "Doe",
  "email": "john@example.com",
  "department": "IT",
  "salary": 50000.0
}
```

## 2. Get All Employees (GET)

### Request
```bash
curl -X GET http://localhost:8080/api/employees \
  -H "Content-Type: application/json"
```

### Response (200 OK)
```json
[
  {
    "id": 1,
    "firstName": "John",
    "lastName": "Doe",
    "email": "john@example.com",
    "department": "IT",
    "salary": 50000.0
  },
  {
    "id": 2,
    "firstName": "Jane",
    "lastName": "Smith",
    "email": "jane@example.com",
    "department": "HR",
    "salary": 45000.0
  }
]
```

## 3. Get Employee by ID (GET)

### Request
```bash
curl -X GET http://localhost:8080/api/employees/1 \
  -H "Content-Type: application/json"
```

### Response (200 OK)
```json
{
  "id": 1,
  "firstName": "John",
  "lastName": "Doe",
  "email": "john@example.com",
  "department": "IT",
  "salary": 50000.0
}
```

## 4. Update Employee (PUT)

### Request
```bash
curl -X PUT http://localhost:8080/api/employees/1 \
  -H "Content-Type: application/json" \
  -d '{
    "firstName": "John",
    "lastName": "Smith",
    "email": "john.smith@example.com",
    "department": "Finance",
    "salary": 60000.0
  }'
```

### Response (200 OK)
```json
{
  "id": 1,
  "firstName": "John",
  "lastName": "Smith",
  "email": "john.smith@example.com",
  "department": "Finance",
  "salary": 60000.0
}
```

## 5. Delete Employee (DELETE)

### Request
```bash
curl -X DELETE http://localhost:8080/api/employees/1 \
  -H "Content-Type: application/json"
```

### Response (204 No Content)
```
No response body
```

## 6. Get Employees by Department (GET)

### Request
```bash
curl -X GET http://localhost:8080/api/employees/department/IT \
  -H "Content-Type: application/json"
```

### Response (200 OK)
```json
[
  {
    "id": 1,
    "firstName": "John",
    "lastName": "Doe",
    "email": "john@example.com",
    "department": "IT",
    "salary": 50000.0
  }
]
```

## 7. Search Employees by Name (GET)

### Request
```bash
curl -X GET "http://localhost:8080/api/employees/search?name=John" \
  -H "Content-Type: application/json"
```

### Response (200 OK)
```json
[
  {
    "id": 1,
    "firstName": "John",
    "lastName": "Doe",
    "email": "john@example.com",
    "department": "IT",
    "salary": 50000.0
  }
]
```

## Sample Test Data

### Create Multiple Employees

#### Employee 1
```json
{
  "firstName": "John",
  "lastName": "Doe",
  "email": "john@example.com",
  "department": "IT",
  "salary": 50000.0
}
```

#### Employee 2
```json
{
  "firstName": "Jane",
  "lastName": "Smith",
  "email": "jane@example.com",
  "department": "HR",
  "salary": 45000.0
}
```

#### Employee 3
```json
{
  "firstName": "Mike",
  "lastName": "Johnson",
  "email": "mike@example.com",
  "department": "IT",
  "salary": 55000.0
}
```

#### Employee 4
```json
{
  "firstName": "Sarah",
  "lastName": "Williams",
  "email": "sarah@example.com",
  "department": "Finance",
  "salary": 60000.0
}
```

## Validation Error Examples

### Invalid Email Format
```bash
curl -X POST http://localhost:8080/api/employees \
  -H "Content-Type: application/json" \
  -d '{
    "firstName": "John",
    "lastName": "Doe",
    "email": "invalid-email",
    "department": "IT",
    "salary": 50000.0
  }'
```

Response (400 Bad Request)
```json
{
  "status": 400,
  "error": "Bad Request",
  "message": "Email should be valid"
}
```

### Missing Required Field
```bash
curl -X POST http://localhost:8080/api/employees \
  -H "Content-Type: application/json" \
  -d '{
    "lastName": "Doe",
    "email": "john@example.com",
    "department": "IT",
    "salary": 50000.0
  }'
```

Response (400 Bad Request)
```json
{
  "status": 400,
  "error": "Bad Request",
  "message": "First name is required"
}
```

### Negative Salary
```bash
curl -X POST http://localhost:8080/api/employees \
  -H "Content-Type: application/json" \
  -d '{
    "firstName": "John",
    "lastName": "Doe",
    "email": "john@example.com",
    "department": "IT",
    "salary": -50000.0
  }'
```

Response (400 Bad Request)
```json
{
  "status": 400,
  "error": "Bad Request",
  "message": "Salary must be greater than zero"
}
```

## Testing Workflow

1. **Create 4 employees** using the sample test data
2. **Get all employees** to verify creation
3. **Search by name** to test search functionality
4. **Filter by department** to test filtering
5. **Update an employee** to test update functionality
6. **Get by ID** to verify the update
7. **Delete an employee** to test delete functionality
8. **Get all employees** to verify deletion

## Notes

- All timestamps are in ISO 8601 format
- Emails must be unique in the database
- Salary validation ensures positive values only
- All text fields are case-sensitive for matching
- Department search is case-sensitive
- First name search is case-insensitive
