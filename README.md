# Employee Management REST API

A production-quality **CRUD RESTful API** built with **Spring Boot 3**, **Spring Data JPA**, and **H2** (dev) / pluggable database for production.

---

## Tech Stack

| Layer | Technology |
|-------|-----------|
| Framework | Spring Boot 3.2 |
| ORM | Spring Data JPA + Hibernate |
| Validation | Jakarta Bean Validation |
| Database | H2 (in-memory, dev) |
| Build | Maven |
| Java | Java 17 |
| Testing | JUnit 5 + Mockito |

---

## Project Structure

```
src/main/java/com/devproject/employeeapi/
├── controller/         → REST endpoints
│   └── EmployeeController.java
├── service/            → Business logic
│   ├── EmployeeService.java (interface)
│   └── EmployeeServiceImpl.java
├── repository/         → Data access layer
│   └── EmployeeRepository.java
├── model/              → JPA Entity
│   └── Employee.java
├── dto/                → Request/Response DTOs
│   ├── EmployeeRequestDTO.java
│   ├── EmployeeResponseDTO.java
│   └── ApiResponse.java  (generic envelope)
├── exception/          → Custom exceptions & global handler
│   ├── ResourceNotFoundException.java
│   ├── DuplicateResourceException.java
│   └── GlobalExceptionHandler.java
└── DataSeeder.java     → Seeds demo data on startup
```

---

## Getting Started

### Prerequisites
- Java 17+
- Maven 3.8+

### Run Locally

```bash
# Clone the repo
git clone https://github.com/YOUR_USERNAME/employee-api.git
cd employee-api

# Build & run
mvn spring-boot:run
```

The server starts at **http://localhost:8080**

### H2 Console (Dev)
Visit **http://localhost:8080/h2-console**
- JDBC URL: `jdbc:h2:mem:employeedb`
- Username: `sa` | Password: *(empty)*

---

## API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| `POST` | `/api/v1/employees` | Create new employee |
| `GET` | `/api/v1/employees` | Get all employees |
| `GET` | `/api/v1/employees?department=Engineering` | Filter by department |
| `GET` | `/api/v1/employees/{id}` | Get employee by ID |
| `PUT` | `/api/v1/employees/{id}` | Update employee |
| `DELETE` | `/api/v1/employees/{id}` | Delete employee |

---

## HTTP Status Codes

| Status | Meaning |
|--------|---------|
| `200 OK` | Successful GET / PUT / DELETE |
| `201 Created` | Successful POST |
| `400 Bad Request` | Validation failure |
| `404 Not Found` | Employee not found |
| `409 Conflict` | Duplicate email |
| `500 Internal Server Error` | Unexpected error |

---

## Request / Response Format

### Create Employee — `POST /api/v1/employees`

**Request Body:**
```json
{
  "firstName": "John",
  "lastName": "Doe",
  "email": "john.doe@company.com",
  "department": "Engineering",
  "position": "Backend Developer",
  "salary": 85000
}
```

**Response `201 Created`:**
```json
{
  "success": true,
  "message": "Employee created successfully",
  "data": {
    "id": 5,
    "firstName": "John",
    "lastName": "Doe",
    "email": "john.doe@company.com",
    "department": "Engineering",
    "position": "Backend Developer",
    "salary": 85000.0,
    "createdAt": "2024-01-15T10:30:00",
    "updatedAt": "2024-01-15T10:30:00"
  },
  "timestamp": "2024-01-15T10:30:00"
}
```

### Validation Error — `400 Bad Request`
```json
{
  "success": false,
  "message": "Validation failed",
  "data": {
    "email": "Email must be a valid email address",
    "firstName": "First name is required"
  }
}
```

---

## Running Tests

```bash
mvn test
```

---

## Switching to MySQL / PostgreSQL (Production)

Replace the H2 dependency in `pom.xml` with your driver and update `application.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/employeedb
spring.datasource.username=root
spring.datasource.password=yourpassword
spring.jpa.hibernate.ddl-auto=update
spring.jpa.database-platform=org.hibernate.dialect.MySQLDialect
```
