# Spring Boot CRUD Application

A comprehensive RESTful API application for Employee Management built with Spring Boot, Spring Data JPA, Hibernate, and MySQL. This project demonstrates best practices in Java application development including CRUD operations, unit testing, and REST API design.

## 🚀 Features

- **Complete CRUD Operations**: Create, Read, Update, Delete employee records
- **RESTful API**: Well-designed REST endpoints with proper HTTP status codes
- **Spring Data JPA & Hibernate**: ORM-based database operations with automatic schema management
- **MySQL Database**: Persistent data storage with proper schema design
- **Validation**: Bean validation with custom validation messages
- **Unit Testing**: Comprehensive test coverage with JUnit 5 and Mockito
- **Exception Handling**: Structured error handling and meaningful error messages
- **Search & Filter**: Advanced search by department and employee name
- **Timestamps**: Automatic tracking of created_at and updated_at timestamps

## 📋 Project Structure

```
src/
├── main/
│   ├── java/com/crud/
│   │   ├── CrudApplication.java                 # Main Spring Boot application
│   │   ├── controller/
│   │   │   └── EmployeeController.java         # REST API endpoints
│   │   ├── service/
│   │   │   └── EmployeeService.java            # Business logic
│   │   ├── repository/
│   │   │   └── EmployeeRepository.java         # JPA repository
│   │   ├── entity/
│   │   │   └── Employee.java                   # JPA entity
│   │   └── dto/
│   │       └── EmployeeDTO.java                # Data transfer object
│   └── resources/
│       └── application.properties               # Configuration
└── test/
    ├── java/com/crud/
    │   ├── controller/
    │   │   └── EmployeeControllerTest.java    # Controller tests
    │   ├── service/
    │   │   └── EmployeeServiceTest.java       # Service tests
    │   └── repository/
    │       └── EmployeeRepositoryTest.java    # Repository tests
    └── resources/
        └── application-test.properties         # Test configuration
```

## 🛠 Technology Stack

- **Java 17**: Latest LTS version
- **Spring Boot 3.1.5**: Latest stable version
- **Spring Data JPA**: Data access layer
- **Hibernate 6.2**: ORM framework
- **MySQL 8.0**: Database
- **JUnit 5**: Testing framework
- **Mockito**: Mocking framework
- **Maven**: Build tool
- **Lombok**: Reduces boilerplate code

## 📦 Dependencies

### Core Dependencies
- spring-boot-starter-web
- spring-boot-starter-data-jpa
- spring-boot-starter-validation
- mysql-connector-java

### Testing Dependencies
- spring-boot-starter-test
- junit-jupiter
- mockito-core
- mockito-junit-jupiter
- h2database (in-memory for testing)

## 🔧 Prerequisites

- Java 17 or higher
- MySQL 8.0 or higher
- Maven 3.6.0 or higher

## 📝 Installation & Setup

### 1. Clone or Extract the Project
```bash
cd spring-boot-crud
```

### 2. Create MySQL Database
```sql
CREATE DATABASE employee_db;
USE employee_db;
```

### 3. Update Database Configuration
Edit `src/main/resources/application.properties`:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/employee_db
spring.datasource.username=root
spring.datasource.password=your_password
```

### 4. Build the Project
```bash
mvn clean install
```

### 5. Run the Application
```bash
mvn spring-boot:run
```

The application will start on `http://localhost:8080`

## 🧪 Running Tests

### Run All Tests
```bash
mvn test
```

### Run Specific Test Class
```bash
mvn test -Dtest=EmployeeServiceTest
```

### Run with Coverage (requires jacoco plugin)
```bash
mvn test jacoco:report
```

## 📚 REST API Endpoints

### Employee Management

#### 1. Create Employee
```
POST /api/employees
Content-Type: application/json

{
  "firstName": "John",
  "lastName": "Doe",
  "email": "john@example.com",
  "department": "IT",
  "salary": 50000.0
}

Response: 201 Created
```

#### 2. Get All Employees
```
GET /api/employees

Response: 200 OK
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

#### 3. Get Employee by ID
```
GET /api/employees/1

Response: 200 OK
{
  "id": 1,
  "firstName": "John",
  "lastName": "Doe",
  "email": "john@example.com",
  "department": "IT",
  "salary": 50000.0
}
```

#### 4. Update Employee
```
PUT /api/employees/1
Content-Type: application/json

{
  "firstName": "John",
  "lastName": "Smith",
  "email": "john.smith@example.com",
  "department": "Finance",
  "salary": 60000.0
}

Response: 200 OK
```

#### 5. Delete Employee
```
DELETE /api/employees/1

Response: 204 No Content
```

#### 6. Get Employees by Department
```
GET /api/employees/department/IT

Response: 200 OK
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

#### 7. Search Employees by Name
```
GET /api/employees/search?name=John

Response: 200 OK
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

## 📊 Database Schema

### Employees Table
```sql
CREATE TABLE employees (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  first_name VARCHAR(255) NOT NULL,
  last_name VARCHAR(255) NOT NULL,
  email VARCHAR(255) NOT NULL UNIQUE,
  department VARCHAR(255) NOT NULL,
  salary DOUBLE NOT NULL,
  created_at DATETIME NOT NULL,
  updated_at DATETIME,
  INDEX idx_email (email),
  INDEX idx_department (department)
);
```

## 🧬 Code Examples

### Creating an Employee (Service Layer)
```java
EmployeeDTO employeeDTO = EmployeeDTO.builder()
    .firstName("John")
    .lastName("Doe")
    .email("john@example.com")
    .department("IT")
    .salary(50000.0)
    .build();

EmployeeDTO createdEmployee = employeeService.createEmployee(employeeDTO);
```

### Unit Test Example
```java
@Test
void testCreateEmployee() {
    when(employeeRepository.save(any(Employee.class))).thenReturn(employee);
    
    EmployeeDTO result = employeeService.createEmployee(employeeDTO);
    
    assertNotNull(result);
    assertEquals("John", result.getFirstName());
    verify(employeeRepository, times(1)).save(any(Employee.class));
}
```

## ✅ Validation Rules

- **First Name**: Required, cannot be blank
- **Last Name**: Required, cannot be blank
- **Email**: Required, must be valid email format, unique in database
- **Department**: Required, cannot be blank
- **Salary**: Must be positive number

### Example Error Response
```json
{
  "timestamp": "2024-11-17T10:30:00",
  "status": 400,
  "error": "Validation Failed",
  "message": "Email should be valid"
}
```

## 🔍 Key Components

### Entity (Employee.java)
- JPA entity with auto-generated ID
- Validation annotations
- Automatic timestamp management (createdAt, updatedAt)
- Unique email constraint

### Repository (EmployeeRepository.java)
- Extends JpaRepository for CRUD operations
- Custom query methods (findByDepartment, findByFirstNameContainingIgnoreCase)
- Query derivation from method names

### Service (EmployeeService.java)
- Business logic layer
- DTO conversion
- Transactional operations
- Exception handling

### Controller (EmployeeController.java)
- REST endpoints with proper HTTP methods
- Request validation
- Response with appropriate status codes
- API documentation via comments

## 🧪 Test Coverage

### Unit Tests Included
1. **EmployeeServiceTest** (8 tests)
   - Create employee
   - Get employee by ID (success and not found)
   - Get all employees
   - Update employee
   - Delete employee
   - Get employees by department
   - Search employees by name

2. **EmployeeControllerTest** (8 tests)
   - POST endpoint tests
   - GET endpoints (single, all, by department, search)
   - PUT endpoint test
   - DELETE endpoint test
   - Validation tests

3. **EmployeeRepositoryTest** (8 tests)
   - Save operations
   - Find by ID
   - Find by email
   - Find by department
   - Case-insensitive name search
   - Update operations
   - Delete operations
   - Find all

## 🚀 Building from Source

### Compile Project
```bash
mvn clean compile
```

### Package Application
```bash
mvn clean package
```

### Run as JAR
```bash
java -jar target/spring-boot-crud-1.0.0.jar
```

## 📝 Configuration Files

### application.properties
- Database connection settings
- JPA/Hibernate configuration
- Logging levels
- Server port configuration

### application-test.properties
- H2 in-memory database for testing
- Test-specific JPA settings

## 🔐 Best Practices Implemented

1. **Separation of Concerns**: Controller, Service, Repository layers
2. **DTO Pattern**: Data transfer objects for API requests/responses
3. **Validation**: Input validation at entity and DTO level
4. **Exception Handling**: Meaningful error messages
5. **Testing**: Unit tests with Mockito and JUnit 5
6. **Transactions**: Proper transaction management
7. **Database Indexing**: Indexes on frequently queried columns
8. **Timestamps**: Automatic audit timestamps
9. **Code Documentation**: Javadoc comments on key methods
10. **Dependency Injection**: Constructor-based DI with Lombok

## 📄 License

This project is provided as-is for learning and development purposes.

## 🤝 Contributing

Feel free to extend this project with:
- Pagination support
- Advanced filtering
- API documentation (Swagger/OpenAPI)
- Global exception handler
- Security (Spring Security)
- Caching (Redis)

## 📞 Support

For questions or issues, refer to the following resources:
- [Spring Boot Documentation](https://spring.io/projects/spring-boot)
- [Spring Data JPA Documentation](https://spring.io/projects/spring-data-jpa)
- [Hibernate Documentation](https://hibernate.org/)
- [JUnit 5 Documentation](https://junit.org/junit5/)
