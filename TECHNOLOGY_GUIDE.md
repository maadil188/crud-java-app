# Complete Technology Guide: Java CRUD Application Stack

## Table of Contents
1. [Core Java](#core-java)
2. [Spring Boot](#spring-boot)
3. [Hibernate & JPA](#hibernate--jpa)
4. [RESTful APIs](#restful-apis)
5. [JSON](#json)
6. [Web Services](#web-services)
7. [MySQL](#mysql)
8. [Unit Testing Frameworks](#unit-testing-frameworks)
9. [Agile Scrum Master](#agile-scrum-master)
10. [How They Work Together](#how-they-work-together)

---

## Core Java

### What is Core Java?

Core Java is the foundational Java programming language that provides the basic building blocks for all Java applications. It includes:
- Object-Oriented Programming (OOP)
- Data types, variables, and operators
- Control structures (loops, conditionals)
- Exception handling
- Collections framework
- Threads and concurrency
- File I/O operations

### Why Use Core Java?

1. **Platform Independence**: "Write once, run anywhere" (WORA)
2. **Object-Oriented**: Promotes code reusability and maintainability
3. **Strong Type System**: Catches errors at compile time
4. **Rich Ecosystem**: Vast libraries and frameworks available
5. **Security**: Built-in security features
6. **Multithreading**: Native support for concurrent programming

### Key Concepts in Our Application

#### 1. Classes and Objects
```java
// Entity class - represents a database record
@Entity
@Table(name = "employees")
public class Employee {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotBlank(message = "First name is required")
    private String firstName;
    
    @Email(message = "Email should be valid")
    private String email;
    
    private Double salary;
}
```

**Why?** Classes encapsulate data and behavior. The `Employee` class represents an employee with properties and validation rules.

#### 2. Exception Handling
```java
public Employee getEmployeeById(Long id) {
    return employeeRepository.findById(id)
        .orElseThrow(() -> new RuntimeException("Employee not found with id: " + id));
}
```

**Why?** Handles errors gracefully. If an employee doesn't exist, we throw an exception instead of returning null, preventing NullPointerException.

#### 3. Collections Framework
```java
public List<EmployeeDTO> getAllEmployees() {
    return employeeRepository.findAll()
            .stream()
            .map(this::convertEntityToDto)
            .collect(Collectors.toList());
}
```

**Why?** Collections (List, Map, Set) are used to store multiple objects. Stream API provides functional programming capabilities for data transformation.

#### 4. Generics
```java
public interface EmployeeRepository extends JpaRepository<Employee, Long> {
    Optional<Employee> findByEmail(String email);
}
```

**Why?** Generics (`<Employee, Long>`) provide type safety and eliminate casting. `Optional<Employee>` safely handles null values.

### How It Works in Our App

```
User Request 
    ↓
Controller receives request
    ↓
Service processes business logic (using Core Java)
    ↓
Repository queries database
    ↓
Database returns Employee object
    ↓
Controller converts to DTO (Data Transfer Object)
    ↓
JSON response sent to user
```

---

## Spring Boot

### What is Spring Boot?

Spring Boot is a framework that simplifies building production-ready Spring applications. It:
- Provides auto-configuration for common tasks
- Includes embedded servers (Tomcat, Jetty)
- Offers dependency injection and inversion of control
- Manages application lifecycle
- Provides various starter dependencies

### Why Use Spring Boot?

1. **Reduced Configuration**: Auto-configuration eliminates boilerplate code
2. **Embedded Server**: No need to deploy WAR files; application runs as JAR
3. **Production Ready**: Built-in monitoring, metrics, and health checks
4. **Dependency Injection**: Loose coupling and easier testing
5. **Convention over Configuration**: Sensible defaults reduce decision-making

### Key Concepts in Our Application

#### 1. Application Class
```java
@SpringBootApplication
public class CrudApplication {
    public static void main(String[] args) {
        SpringApplication.run(CrudApplication.class, args);
    }
}
```

**What happens?**
- `@SpringBootApplication` combines:
  - `@Configuration` - marks class as configuration source
  - `@EnableAutoConfiguration` - enables Spring Boot auto-config
  - `@ComponentScan` - scans for components/beans
- `SpringApplication.run()` starts the embedded Tomcat server on port 8080

#### 2. Auto-Configuration Example

**Our pom.xml:**
```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-web</artifactId>
</dependency>
```

**What Spring Boot does automatically:**
- Configures Tomcat server
- Sets up Spring MVC
- Configures Jackson for JSON serialization
- Configures logging
- Sets up default error handling

**Without Spring Boot, you'd need:** 50+ lines of XML configuration!

#### 3. Dependency Injection

```java
@Service
@RequiredArgsConstructor  // Lombok generates constructor
public class EmployeeService {
    
    private final EmployeeRepository employeeRepository;
    
    public EmployeeDTO createEmployee(EmployeeDTO employeeDTO) {
        Employee employee = convertDtoToEntity(employeeDTO);
        Employee savedEmployee = employeeRepository.save(employee);
        return convertEntityToDto(savedEmployee);
    }
}
```

**How it works:**
1. Spring creates `EmployeeRepository` bean
2. Spring injects it into `EmployeeService`
3. Service uses repository without manually creating it
4. Loose coupling makes testing easier

**Benefits:**
- Easy to mock for testing
- Easy to swap implementations
- Cleaner code

#### 4. Component Scanning

```java
@RestController
@RequestMapping("/api/employees")
public class EmployeeController {
    // Spring automatically discovers and manages this
}
```

**How it works:**
1. `@RestController` marks this as a Spring component
2. Spring's component scanner finds it during startup
3. Spring creates a bean and manages its lifecycle
4. When HTTP requests come in, Spring routes them to appropriate methods

### Application Properties

```properties
# Server Configuration
server.port=8080
server.servlet.context-path=/

# Database Configuration
spring.datasource.url=jdbc:mysql://localhost:3306/employee_db
spring.datasource.username=root
spring.datasource.password=AtmezAi

# JPA/Hibernate Configuration
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
```

**Why each setting?**
- `server.port=8080` - Port to listen on
- `spring.datasource.*` - Database connection details
- `spring.jpa.hibernate.ddl-auto=update` - Automatically update schema
- `spring.jpa.show-sql=true` - Log SQL queries (debugging)

---

## Hibernate & JPA

### What is JPA?

**JPA** (Java Persistence API) is a specification for object-relational mapping (ORM). It defines:
- How to map Java objects to database tables
- How to perform database operations
- Annotations to configure mappings

### What is Hibernate?

**Hibernate** is the most popular implementation of JPA. It:
- Translates Java objects to SQL queries
- Manages database sessions
- Handles transactions
- Provides caching mechanisms

### Why Use Hibernate & JPA?

1. **Object-Oriented Database Access**: Work with objects, not SQL
2. **Database Independence**: Switch databases with minimal code changes
3. **Automatic SQL Generation**: No need to write SQL queries
4. **Lazy Loading**: Load data only when needed
5. **Transaction Management**: Handle complex transactions easily
6. **Caching**: Improve performance with caching

### Key Concepts in Our Application

#### 1. Entity Mapping

```java
@Entity                          // This is a database table
@Table(name = "employees")       // Table name
public class Employee {
    
    @Id                          // Primary key
    @GeneratedValue(strategy = GenerationType.IDENTITY)  // Auto-increment
    private Long id;
    
    @Column(nullable = false)    // NOT NULL constraint
    private String firstName;
    
    @Column(unique = true)       // UNIQUE constraint
    private String email;
    
    @Column(name = "created_at") // Custom column name
    private LocalDateTime createdAt;
    
    @PrePersist                  // Called before insert
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
```

**Equivalent SQL:**
```sql
CREATE TABLE employees (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    first_name VARCHAR(255) NOT NULL,
    email VARCHAR(255) UNIQUE,
    created_at DATETIME,
    ...
);
```

**Why use annotations?**
- Keep data model and mapping together
- No separate XML configuration needed
- Type-safe
- Easy to refactor

#### 2. Repository Pattern

```java
@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Long> {
    
    // JpaRepository provides:
    // save(), findById(), findAll(), delete(), etc.
    
    // Custom query methods
    Optional<Employee> findByEmail(String email);
    List<Employee> findByDepartment(String department);
    List<Employee> findByFirstNameContainingIgnoreCase(String firstName);
}
```

**How it works:**
```
Interface Definition
    ↓
Spring Data JPA processes it
    ↓
Generates implementation at runtime
    ↓
Implements standard CRUD operations
    ↓
Parses custom method names to generate queries
```

**Examples of generated queries:**

```java
// Method: findByEmail(String email)
// Generated SQL: SELECT * FROM employees WHERE email = ?

// Method: findByDepartment(String department)
// Generated SQL: SELECT * FROM employees WHERE department = ?

// Method: findByFirstNameContainingIgnoreCase(String firstName)
// Generated SQL: SELECT * FROM employees WHERE LOWER(first_name) LIKE LOWER(?)
```

#### 3. Lifecycle Management

```java
@Service
public class EmployeeService {
    
    public EmployeeDTO createEmployee(EmployeeDTO employeeDTO) {
        // Transient state: object not yet in database
        Employee employee = new Employee();
        employee.setFirstName(employeeDTO.getFirstName());
        
        // Persistent state: object saved to database
        Employee savedEmployee = employeeRepository.save(employee);
        
        // Detached state: transaction ended, but object still exists
        return convertEntityToDto(savedEmployee);
    }
}
```

**Entity States:**
1. **Transient**: New object, not in database, no ID
2. **Persistent**: Managed by JPA, has ID, in database
3. **Detached**: Was persistent, but session ended
4. **Removed**: Deleted from database

---

## RESTful APIs

### What is REST?

**REST** (Representational State Transfer) is an architectural style for designing networked applications. It uses:
- **HTTP Methods** for operations
- **Resources** (URIs) to identify what to operate on
- **Representations** (JSON/XML) to transfer data
- **Stateless** communication

### Why Use REST?

1. **Simplicity**: Easy to understand and implement
2. **Scalability**: Stateless design allows horizontal scaling
3. **Web Standards**: Uses HTTP, which is universal
4. **Language Agnostic**: Works with any programming language
5. **Cacheable**: HTTP caching mechanisms can be used
6. **Uniform Interface**: Consistent API design

### REST Principles

#### 1. Resource-Oriented Design

```
Instead of:  /getEmployee, /createEmployee, /updateEmployee
Use:         GET /api/employees/{id}
             POST /api/employees
             PUT /api/employees/{id}
```

**Why?** Focuses on resources (employees) rather than actions. More intuitive and RESTful.

#### 2. HTTP Methods (CRUD)

| Method | Operation | Idempotent | Use Case |
|--------|-----------|-----------|----------|
| **GET** | Read | Yes | Retrieve data, should not modify |
| **POST** | Create | No | Create new resource |
| **PUT** | Update (full) | Yes | Update entire resource |
| **PATCH** | Update (partial) | No | Update specific fields |
| **DELETE** | Delete | Yes | Remove resource |

**Example in our app:**

```java
@RestController
@RequestMapping("/api/employees")
public class EmployeeController {
    
    @PostMapping
    public ResponseEntity<EmployeeDTO> createEmployee(
            @Valid @RequestBody EmployeeDTO employeeDTO) {
        EmployeeDTO created = employeeService.createEmployee(employeeDTO);
        return new ResponseEntity<>(created, HttpStatus.CREATED);  // 201
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<EmployeeDTO> getEmployeeById(@PathVariable Long id) {
        EmployeeDTO employee = employeeService.getEmployeeById(id);
        return new ResponseEntity<>(employee, HttpStatus.OK);  // 200
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<EmployeeDTO> updateEmployee(
            @PathVariable Long id,
            @Valid @RequestBody EmployeeDTO employeeDTO) {
        EmployeeDTO updated = employeeService.updateEmployee(id, employeeDTO);
        return new ResponseEntity<>(updated, HttpStatus.OK);  // 200
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEmployee(@PathVariable Long id) {
        employeeService.deleteEmployee(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);  // 204
    }
}
```

#### 3. HTTP Status Codes

| Code | Meaning | When to Use |
|------|---------|------------|
| **200** | OK | Successful GET/PUT request |
| **201** | Created | Successful POST request |
| **204** | No Content | Successful DELETE request |
| **400** | Bad Request | Invalid input data |
| **404** | Not Found | Resource doesn't exist |
| **500** | Internal Server Error | Server error |

#### 4. Request/Response Example

**Request:**
```http
POST /api/employees HTTP/1.1
Host: localhost:8080
Content-Type: application/json

{
  "firstName": "John",
  "lastName": "Doe",
  "email": "john@example.com",
  "department": "IT",
  "salary": 50000.0
}
```

**Response (201 Created):**
```http
HTTP/1.1 201 Created
Content-Type: application/json

{
  "id": 1,
  "firstName": "John",
  "lastName": "Doe",
  "email": "john@example.com",
  "department": "IT",
  "salary": 50000.0
}
```

### Advantages of Our REST API Design

1. **Clear endpoints**: `/api/employees` is intuitive
2. **Standard methods**: Uses GET, POST, PUT, DELETE appropriately
3. **Proper status codes**: Returns 201 for creation, 204 for deletion
4. **Consistent naming**: Resource names are plural
5. **Versioning ready**: Can add `/api/v2/` in future

---

## JSON

### What is JSON?

**JSON** (JavaScript Object Notation) is a lightweight data format for exchanging data. It's human-readable and easy to parse.

### JSON Structure

```json
{
  "id": 1,
  "firstName": "John",
  "lastName": "Doe",
  "email": "john@example.com",
  "department": "IT",
  "salary": 50000.0,
  "active": true,
  "skills": ["Java", "Spring", "MySQL"],
  "address": {
    "street": "123 Main St",
    "city": "New York"
  }
}
```

**JSON Types:**
- **String**: "John" (in quotes)
- **Number**: 50000.0 (integer or decimal)
- **Boolean**: true/false
- **Array**: [1, 2, 3] or ["Java", "Python"]
- **Object**: { "key": "value" }
- **Null**: null

### Why Use JSON?

1. **Human Readable**: Easy to understand and debug
2. **Lightweight**: Smaller than XML, faster transmission
3. **Language Independent**: Works with any programming language
4. **Browser Compatible**: Natively supported by JavaScript
5. **Easy Parsing**: Available in all modern languages

### JSON in Our Application

#### Request Example (Create Employee)
```json
POST /api/employees

{
  "firstName": "Jane",
  "lastName": "Smith",
  "email": "jane@example.com",
  "department": "HR",
  "salary": 45000.0
}
```

#### Response Example (Get Employee)
```json
GET /api/employees/1

{
  "id": 1,
  "firstName": "John",
  "lastName": "Doe",
  "email": "john@example.com",
  "department": "IT",
  "salary": 50000.0
}
```

#### Array Response (Get All Employees)
```json
GET /api/employees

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

### Spring Boot's JSON Handling

```java
@RestController
public class EmployeeController {
    
    @PostMapping("/api/employees")
    public EmployeeDTO createEmployee(@RequestBody EmployeeDTO employeeDTO) {
        // Spring automatically converts JSON to Java object
        // JSON input → ObjectMapper → EmployeeDTO
        
        EmployeeDTO created = employeeService.createEmployee(employeeDTO);
        
        // Spring automatically converts Java object to JSON
        // EmployeeDTO → ObjectMapper → JSON output
        return created;
    }
}
```

**Behind the scenes:**
1. Client sends JSON string
2. Spring Boot uses Jackson ObjectMapper
3. Jackson deserializes JSON to Java object
4. Service processes the object
5. Jackson serializes Java object back to JSON
6. JSON sent to client

---

## Web Services

### What Are Web Services?

Web Services are applications that communicate over the network using standard web protocols. They allow:
- Different systems to communicate
- Data exchange between applications
- Remote procedure calls over HTTP

### Types of Web Services

#### 1. SOAP Web Services
- Uses XML for data exchange
- More complex, heavier
- Built-in security features
- Used in enterprise systems

#### 2. REST Web Services (Our Choice)
- Uses JSON/XML for data exchange
- Lightweight, simpler
- Built on HTTP standards
- Modern, widely adopted

### Why REST Web Services?

1. **Simplicity**: Easy to learn and implement
2. **Performance**: Lightweight, faster
3. **Scalability**: Stateless design
4. **Flexibility**: Works with different data formats
5. **Browser Friendly**: Can be tested in browser

### Our Application as a Web Service

```
Client (Web, Mobile, Desktop)
    ↓
HTTP Request
    ↓
Spring Boot Server
    ↓
Processing
    ↓
HTTP Response (JSON)
    ↓
Client processes response
```

**Advantages:**
- Client doesn't need to know implementation details
- Can change backend without affecting clients
- Multiple clients can use same API
- Easy to scale

### Example: Multi-Client Scenario

```
Web Browser
    ↓ GET /api/employees
    ↓ JSON response
    ↓ Display in HTML table

Mobile App (iOS/Android)
    ↓ GET /api/employees
    ↓ JSON response
    ↓ Display in mobile UI

Third-party system
    ↓ POST /api/employees
    ↓ Create new employee
    ↓ JSON response
    ↓ Confirm creation
```

All clients use the same backend API!

---

## MySQL

### What is MySQL?

**MySQL** is an open-source relational database management system (RDBMS). It stores data in tables with rows and columns.

### Why Use MySQL?

1. **Open Source**: Free to use
2. **Reliable**: ACID compliance (Atomicity, Consistency, Isolation, Durability)
3. **Secure**: User authentication and privileges
4. **Performance**: Optimized for read operations
5. **Scalable**: Can handle large datasets
6. **Cross-platform**: Works on Linux, Windows, macOS

### Database Design in Our App

#### Schema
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

**Design Decisions:**

1. **Auto-increment ID**: Unique identifier for each employee
2. **VARCHAR(255)**: Text fields with max length
3. **DOUBLE**: Salary with decimal places
4. **NOT NULL**: Required fields
5. **UNIQUE**: Email must be unique (no duplicates)
6. **DATETIME**: Timestamp for audit trail
7. **Indexes**: Speed up searches

#### Data Example
```
| id | first_name | last_name | email           | department | salary   | created_at          |
|----|------------|-----------|-----------------|------------|----------|-------------------|
| 1  | John       | Doe       | john@example.com | IT         | 50000.00 | 2025-11-17 20:57:51 |
| 2  | Jane       | Smith     | jane@example.com | HR         | 45000.00 | 2025-11-17 20:57:52 |
| 3  | Mike       | Johnson   | mike@example.com | IT         | 55000.00 | 2025-11-17 20:57:53 |
```

### How Hibernate Creates Tables

**Java Entity:**
```java
@Entity
@Table(name = "employees")
public class Employee {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotBlank
    @Column(nullable = false)
    private String firstName;
    
    @Email
    @Column(nullable = false, unique = true)
    private String email;
    
    private Double salary;
}
```

**Application Properties:**
```properties
spring.jpa.hibernate.ddl-auto=update
```

**What Happens:**
1. Application starts
2. Hibernate analyzes entity classes
3. Compares with existing database schema
4. Automatically creates/updates tables
5. No manual SQL needed!

### Query Examples

**Using Hibernate (Java):**
```java
// Find all employees
List<Employee> employees = employeeRepository.findAll();

// Find by email
Optional<Employee> employee = employeeRepository.findByEmail("john@example.com");

// Find by department
List<Employee> itEmployees = employeeRepository.findByDepartment("IT");

// Search by name
List<Employee> results = employeeRepository.findByFirstNameContainingIgnoreCase("John");
```

**Equivalent SQL:**
```sql
-- Find all employees
SELECT * FROM employees;

-- Find by email
SELECT * FROM employees WHERE email = 'john@example.com';

-- Find by department
SELECT * FROM employees WHERE department = 'IT';

-- Search by name
SELECT * FROM employees WHERE LOWER(first_name) LIKE LOWER('%John%');
```

### Advantages of Using MySQL with Hibernate

1. **No SQL needed**: Hibernate generates queries
2. **Type-safe**: Catch errors at compile time
3. **Easy refactoring**: Change column names in one place
4. **Performance**: Hibernate optimizes queries
5. **Portability**: Switch to PostgreSQL with minimal changes

---

## Unit Testing Frameworks

### What is Unit Testing?

Unit testing is testing individual components (units) of code in isolation. A unit is:
- A single method
- A single class
- A single function

### Why Unit Testing?

1. **Early Bug Detection**: Find issues before production
2. **Code Quality**: Forces you to write testable code
3. **Refactoring Confidence**: Change code without breaking it
4. **Documentation**: Tests show how to use code
5. **Reduce Debugging Time**: Know exactly what's broken
6. **Cost Saving**: Fix bugs early = cheaper

### Testing Pyramid

```
        /\
       /  \  (Few)    Integration Tests
      /----\
     /      \  (More) Unit Tests
    /--------\
   /          \(Most) Component Tests
  /____________\
```

**Our Focus:** Unit Tests (middle layer)

### JUnit 5

JUnit is a framework for writing and running tests.

#### Basic Test Example

```java
@ExtendWith(MockitoExtension.class)
class EmployeeServiceTest {
    
    @Mock
    private EmployeeRepository employeeRepository;
    
    @InjectMocks
    private EmployeeService employeeService;
    
    private EmployeeDTO employeeDTO;
    
    @BeforeEach
    void setUp() {
        // Setup test data
        employeeDTO = EmployeeDTO.builder()
                .firstName("John")
                .lastName("Doe")
                .email("john@example.com")
                .department("IT")
                .salary(50000.0)
                .build();
    }
    
    @Test
    void testCreateEmployee() {
        // Arrange (setup)
        Employee employee = new Employee();
        when(employeeRepository.save(any(Employee.class)))
                .thenReturn(employee);
        
        // Act (execute)
        EmployeeDTO result = employeeService.createEmployee(employeeDTO);
        
        // Assert (verify)
        assertNotNull(result);
        assertEquals("John", result.getFirstName());
        verify(employeeRepository, times(1)).save(any(Employee.class));
    }
}
```

**Test Structure (AAA Pattern):**

1. **Arrange**: Set up test data and mocks
2. **Act**: Execute the method being tested
3. **Assert**: Verify the results

### Mockito

Mockito is a mocking framework that helps isolate units for testing.

#### Key Concepts

**1. Mocking (Creating Fakes)**
```java
@Mock
private EmployeeRepository employeeRepository;  // Fake repository
```

**2. Stubbing (Defining Behavior)**
```java
when(employeeRepository.findById(1L))
    .thenReturn(Optional.of(employee));
```

**Means:** "When findById(1L) is called, return the employee object"

**3. Verification (Checking if called)**
```java
verify(employeeRepository, times(1)).findById(1L);
```

**Means:** "Verify that findById was called exactly once"

#### Real-World Example

**Without Mockito (Hard to test):**
```java
class EmployeeServiceTest {
    
    @Test
    void testCreateEmployee() {
        // Problem: Need real database!
        EmployeeService service = new EmployeeService(new EmployeeRepository());
        EmployeeDTO result = service.createEmployee(employeeDTO);
        
        // Test is slow, brittle, depends on database
    }
}
```

**With Mockito (Easy to test):**
```java
@ExtendWith(MockitoExtension.class)
class EmployeeServiceTest {
    
    @Mock
    private EmployeeRepository employeeRepository;  // Fake
    
    @InjectMocks
    private EmployeeService employeeService;  // Service uses fake
    
    @Test
    void testCreateEmployee() {
        // Setup fake behavior
        when(employeeRepository.save(any())).thenReturn(employee);
        
        // Test (no database needed!)
        EmployeeDTO result = employeeService.createEmployee(employeeDTO);
        
        // Test is fast, isolated, doesn't need database
    }
}
```

### Our Test Suite

#### 1. EmployeeServiceTest (8 tests)
```java
✓ testCreateEmployee
✓ testGetEmployeeById
✓ testGetEmployeeById_NotFound
✓ testGetAllEmployees
✓ testUpdateEmployee
✓ testDeleteEmployee
✓ testGetEmployeesByDepartment
✓ testSearchEmployeesByName
```

**What they test:** Business logic in the service layer

#### 2. EmployeeControllerTest (8 tests)
```java
✓ testCreateEmployee
✓ testGetEmployeeById
✓ testGetAllEmployees
✓ testUpdateEmployee
✓ testDeleteEmployee
✓ testGetEmployeesByDepartment
✓ testSearchEmployees
✓ testCreateEmployee_InvalidEmail
```

**What they test:** REST endpoints and HTTP handling

#### 3. EmployeeRepositoryTest (8 tests)
```java
✓ testSaveEmployee
✓ testFindById
✓ testFindByEmail
✓ testFindByDepartment
✓ testFindByFirstNameContainingIgnoreCase
✓ testUpdateEmployee
✓ testDeleteEmployee
✓ testFindAll
```

**What they test:** Database operations with H2 in-memory database

### Running Tests

**Run all tests:**
```bash
mvn test
```

**Output:**
```
[INFO] Running com.crud.service.EmployeeServiceTest
[INFO] Tests run: 8, Failures: 0, Errors: 0, Skipped: 0
[INFO] Running com.crud.controller.EmployeeControllerTest
[INFO] Tests run: 8, Failures: 0, Errors: 0, Skipped: 0
[INFO] Running com.crud.repository.EmployeeRepositoryTest
[INFO] Tests run: 8, Failures: 0, Errors: 0, Skipped: 0
[INFO] Tests run: 24, Failures: 0, Errors: 0, Skipped: 0
```

---

## Agile Scrum Master

### What is Agile?

Agile is a software development methodology that emphasizes:
- **Iterative development**: Build in small increments
- **Customer feedback**: Regular communication with stakeholders
- **Flexibility**: Adapt to changes
- **Quality**: Continuous testing and improvement
- **Teamwork**: Collaborative approach

### Why Agile?

1. **Faster delivery**: Release working software every 1-4 weeks (sprints)
2. **Customer satisfaction**: Regular feedback and adjustments
3. **Quality**: Continuous testing catches bugs early
4. **Flexibility**: Respond to market changes
5. **Risk reduction**: Problems identified early

### Scrum Framework

Scrum is the most popular Agile framework.

#### Key Roles

**1. Product Owner**
- Manages product backlog
- Defines requirements
- Prioritizes features
- Communicates with stakeholders

**2. Scrum Master**
- Facilitates the process
- Removes obstacles
- Conducts ceremonies (meetings)
- Coaches the team
- Ensures adherence to Scrum

**3. Development Team**
- Builds the product
- 5-9 people
- Cross-functional (designers, developers, testers)
- Self-organizing

#### Key Ceremonies

**1. Sprint Planning (4 hours)**
- Team selects work from product backlog
- Estimates story points (effort)
- Creates sprint backlog
- Goal: Define what will be done in sprint

**Example for our CRUD app:**
```
Sprint Goal: Complete Employee CRUD functionality

Stories selected:
- Create Employee API endpoint (5 story points)
- Get Employee by ID endpoint (3 story points)
- Update Employee endpoint (5 story points)
- Delete Employee endpoint (3 story points)
- Unit tests for all endpoints (8 story points)

Total: 24 story points (target for 2-week sprint)
```

**2. Daily Standup (15 minutes)**
- Each team member shares:
  - What they did yesterday
  - What they'll do today
  - Obstacles blocking them

**Example:**
```
Developer 1:
"Yesterday: Implemented createEmployee endpoint
Today: Write tests for createEmployee
Blockers: None"

Developer 2:
"Yesterday: Debugging database connection issue
Today: Complete database configuration
Blockers: Need DBA help with MySQL setup"
```

**3. Sprint Review (2 hours)**
- Demonstrate completed work
- Gather feedback
- Potentially release to production

**Example:**
```
Demo Items:
1. Create Employee - works, tested
2. Get Employee - works, tested
3. Update Employee - works, tested
4. Delete Employee - works, tested
5. Unit tests (24 tests passing)

Feedback:
- UI needed for better usability
- Need pagination for large datasets
- Performance looks good
```

**4. Sprint Retrospective (1.5 hours)**
- Team reflects on process
- Identifies improvements
- Commits to action items

**Example:**
```
What went well?
- Good collaboration between frontend and backend
- Tests caught bugs early
- Communication was clear

What didn't go well?
- Database setup took longer than expected
- Unclear requirements for validation rules

Improvements for next sprint?
- Document requirements better
- Have environment setup before sprint
- Pair programming for complex features
```

#### Key Artifacts

**1. Product Backlog**
Prioritized list of features needed.

```
Priority 1: Core CRUD
  - Create Employee
  - Read Employee
  - Update Employee
  - Delete Employee
  - List all Employees

Priority 2: Advanced Features
  - Search by name
  - Filter by department
  - Pagination
  - Sorting

Priority 3: UI/UX
  - Web Dashboard
  - Mobile App
  - Reporting

Priority 4: Non-functional
  - Performance optimization
  - Security hardening
  - Documentation
```

**2. Sprint Backlog**
Work selected for current sprint.

```
Sprint 1 (2 weeks):
✓ Create Employee endpoint
✓ Read Employee endpoint
✓ Update Employee endpoint
✓ Delete Employee endpoint
✓ Unit tests
✓ API documentation

Velocity: 24 story points
Status: In Progress
Days left: 5
```

**3. User Stories**
Description of a feature from user's perspective.

```
User Story:
As a Manager
I want to create new employee records
So that I can keep track of all employees in my department

Acceptance Criteria:
- User can submit employee information form
- System validates email format
- System saves employee to database
- User receives confirmation message

Story Points: 5
Sprint: 1
Status: In Progress
```

### Applying Agile to Our App

**Sprint 1: Foundation (2 weeks)**
- Setup Spring Boot project
- Database design
- Entity and Repository
- CRUD service layer

**Sprint 2: API (2 weeks)**
- REST endpoints
- Input validation
- Error handling
- API documentation

**Sprint 3: Testing (1 week)**
- Unit tests
- Integration tests
- Test coverage
- Bug fixes

**Sprint 4: UI (2 weeks)**
- HTML dashboard
- Create/Edit forms
- List and search
- Delete confirmation

**Sprint 5: Production (1 week)**
- Performance testing
- Security review
- Documentation
- Release to production

### Scrum Metrics

**1. Velocity**
Average story points completed per sprint.

```
Sprint 1: 20 points
Sprint 2: 22 points
Sprint 3: 21 points
Average Velocity: 21 points per sprint
```

**2. Burn-down Chart**
Shows progress toward sprint goal.

```
Sprint Progress:
Day 1: 24 points remaining
Day 2: 22 points remaining
Day 3: 18 points remaining
Day 4: 15 points remaining
Day 5: 10 points remaining
```

**3. Release Plan**
Which features in which release.

```
Release 1.0 (Q1):
- Core CRUD
- Validation
- Basic search

Release 1.1 (Q2):
- Advanced filtering
- Pagination
- Sorting

Release 2.0 (Q3):
- Web UI
- Mobile app
- Reports
```

---

## How They Work Together

### Complete Data Flow

```
1. CLIENT LAYER (REST Client)
   ↓ HTTP Request (JSON)
   
2. SPRING BOOT
   ↓ Receives request
   ↓ Routes to controller
   
3. CONTROLLER (@RestController)
   ↓ @PostMapping, @GetMapping, @PutMapping
   ↓ Validates input
   ↓ Calls service
   
4. SERVICE (@Service)
   ↓ Business logic
   ↓ Data transformation (Entity ↔ DTO)
   ↓ Calls repository
   
5. REPOSITORY (@Repository)
   ↓ JPA/Hibernate
   ↓ SQL generation
   ↓ Database operations
   
6. MYSQL DATABASE
   ↓ CRUD operations
   ↓ Returns data
   
7. RESPONSE FLOW (Reverse)
   ↓ Entity → DTO
   ↓ DTO → JSON
   ↓ HTTP Response (JSON)
   
8. CLIENT
   ↓ Receives and processes response
```

### Example: Create Employee

**Step 1: Client sends request**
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

**Step 2: Spring Boot receives request**
- Embedded Tomcat receives HTTP request
- Spring DispatcherServlet routes to controller

**Step 3: Controller processes request**
```java
@PostMapping
public ResponseEntity<EmployeeDTO> createEmployee(
        @Valid @RequestBody EmployeeDTO employeeDTO) {
    // Input validation (using @Valid)
    // @Valid checks: firstName not blank, email format, salary positive
    
    EmployeeDTO createdEmployee = employeeService.createEmployee(employeeDTO);
    return new ResponseEntity<>(createdEmployee, HttpStatus.CREATED);
}
```

**Step 4: Service processes business logic**
```java
public EmployeeDTO createEmployee(EmployeeDTO employeeDTO) {
    // Convert DTO to Entity
    Employee employee = Employee.builder()
            .firstName(employeeDTO.getFirstName())
            .lastName(employeeDTO.getLastName())
            .email(employeeDTO.getEmail())
            .department(employeeDTO.getDepartment())
            .salary(employeeDTO.getSalary())
            .build();
    
    // Check if email already exists (duplicate check)
    if (employeeRepository.findByEmail(employeeDTO.getEmail()).isPresent()) {
        throw new RuntimeException("Email already exists");
    }
    
    // Save to repository
    Employee savedEmployee = employeeRepository.save(employee);
    
    // Convert back to DTO
    return convertEntityToDto(savedEmployee);
}
```

**Step 5: Repository saves to database**
```java
// Spring Data JPA automatically:
1. Generates SQL INSERT statement
2. Executes INSERT query on MySQL
3. Returns saved Employee with ID

// Hibernate generates:
INSERT INTO employees (first_name, last_name, email, department, salary, created_at)
VALUES ('John', 'Doe', 'john@example.com', 'IT', 50000.0, NOW());
```

**Step 6: Response flows back**
```java
// Service returns DTO
EmployeeDTO {
    id: 1,
    firstName: "John",
    lastName: "Doe",
    email: "john@example.com",
    department: "IT",
    salary: 50000.0
}

// Controller returns with 201 Created status
// Spring Boot converts DTO to JSON
// JSON sent to client

{
  "id": 1,
  "firstName": "John",
  "lastName": "Doe",
  "email": "john@example.com",
  "department": "IT",
  "salary": 50000.0
}
```

### Architecture Diagram

```
┌─────────────────────────────────────────────────────┐
│              CLIENT (Web/Mobile/Desktop)            │
│                   HTTP Request                       │
└──────────────────────┬──────────────────────────────┘
                       ↓
┌─────────────────────────────────────────────────────┐
│         SPRING BOOT APPLICATION (Port 8080)          │
│                                                      │
│  ┌──────────────────────────────────────────────┐   │
│  │    REST CONTROLLER (@RestController)         │   │
│  │  - @PostMapping, @GetMapping, @PutMapping    │   │
│  │  - Handles HTTP requests                     │   │
│  └──────────────────┬───────────────────────────┘   │
│                     ↓                                │
│  ┌──────────────────────────────────────────────┐   │
│  │    SERVICE (@Service)                        │   │
│  │  - Business logic                            │   │
│  │  - Data transformation (DTO ↔ Entity)        │   │
│  │  - Validation                                │   │
│  └──────────────────┬───────────────────────────┘   │
│                     ↓                                │
│  ┌──────────────────────────────────────────────┐   │
│  │    REPOSITORY (@Repository)                  │   │
│  │  - Data access object                        │   │
│  │  - JPA/Hibernate                             │   │
│  │  - SQL generation                            │   │
│  └──────────────────┬───────────────────────────┘   │
│                     ↓                                │
│  ┌──────────────────────────────────────────────┐   │
│  │    ENTITY & MAPPING                          │   │
│  │  - @Entity, @Table                           │   │
│  │  - @Column, @Id                              │   │
│  └──────────────────┬───────────────────────────┘   │
└──────────────────────┼──────────────────────────────┘
                       ↓
┌──────────────────────────────────────────────────────┐
│            MYSQL DATABASE                            │
│  ┌────────────────────────────────────────────────┐  │
│  │ employees table                                │  │
│  │ id | first_name | last_name | email | salary  │  │
│  │ 1  | John       | Doe       | ...   | 50000   │  │
│  └────────────────────────────────────────────────┘  │
└──────────────────────────────────────────────────────┘
```

### Technology Integration Summary

| Layer | Technology | Purpose |
|-------|-----------|---------|
| **Client** | REST Client | Make HTTP requests |
| **Server** | Spring Boot | Application framework |
| **Controller** | Spring MVC | Handle HTTP requests |
| **Service** | Core Java | Business logic |
| **Repository** | JPA/Hibernate | Database access |
| **Database** | MySQL | Data storage |
| **Communication** | JSON | Data format |
| **Testing** | JUnit 5, Mockito | Verify functionality |
| **Process** | Agile/Scrum | Development methodology |

---

## Benefits of This Architecture

### 1. Separation of Concerns
- Each layer has single responsibility
- Easy to test each layer independently
- Easy to modify one layer without affecting others

### 2. Scalability
- Can add more servers behind load balancer
- Database can be scaled separately
- Services can be deployed independently

### 3. Maintainability
- Clear structure, easy to understand
- Changes localized to relevant layer
- Easier to fix bugs and add features

### 4. Testability
- Mock dependencies for unit tests
- Test each layer independently
- 24 tests covering all functionality

### 5. Reusability
- Same API used by multiple clients
- Services can be shared across controllers
- Database schema independent of application

### 6. Security
- Input validation at controller
- SQL injection prevention via ORM
- Authentication/authorization ready

---

## Conclusion

This Spring Boot CRUD application demonstrates:
- **Core Java** fundamentals (OOP, collections, exception handling)
- **Spring Boot** simplification (auto-config, dependency injection)
- **Hibernate & JPA** database abstraction
- **RESTful APIs** following web standards
- **JSON** for lightweight data exchange
- **MySQL** for reliable data storage
- **Unit Testing** for code quality
- **Agile/Scrum** for iterative development

Each technology works together seamlessly to create a professional, scalable, and maintainable application.

---

## Next Steps

1. **Run the application**: `java -jar target/spring-boot-crud-1.0.0.jar`
2. **Test the API**: Use provided curl commands in API_TESTING_GUIDE.md
3. **Write tests**: Extend test cases for new features
4. **Deploy**: Package as JAR and deploy to server
5. **Monitor**: Check logs and metrics in production

Happy coding! 🎉
