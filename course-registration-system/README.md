# 📚 Course Registration System

An advanced course registration management system built with Spring Boot 4.0

## 🎯 Project Description

A REST API system for managing courses and students, featuring:
- User registration and authentication with JWT
- Course management (create, search, update)
- Student enrollment in courses
- Role-based access control (STUDENT / ADMIN)

## 🛠️ Technologies

| Technology | Version | Description |
|------------|---------|-------------|
| Java | 17 | Programming Language |
| Spring Boot | 4.0.1 | Main Framework |
| Spring Security | - | Security & JWT |
| Spring Data JPA | - | Data Access Layer |
| PostgreSQL | - | Production Database |
| MapStruct | 1.5.5 | DTO Mapping |
| Lombok | - | Boilerplate Reduction |
| Springdoc OpenAPI | 2.8.3 | API Documentation (Swagger) |

## 📁 Project Structure

```
src/main/java/com/shavit/course_registration_system/
├── config/           # Spring Configuration
│   └── DataInitializer.java
├── controller/       # REST Controllers
│   ├── AuthController.java
│   ├── CourseController.java
│   ├── EnrollmentController.java
│   └── UserController.java
├── dto/              # Data Transfer Objects
│   ├── request/      # Request DTOs
│   └── response/     # Response DTOs
├── exception/        # Exception Handling
│   └── GlobalExceptionHandler.java
├── mapper/           # MapStruct Mappers
├── model/            # Entities
│   ├── BaseEntity.java (Auditing)
│   ├── User.java
│   ├── Course.java
│   ├── Enrollment.java
│   └── Role.java
├── repository/       # JPA Repositories
│   └── specification/
├── security/         # JWT & Security
│   ├── JwtService.java
│   └── JwtAuthenticationFilter.java
├── service/          # Business Logic
└── aspect/           # AOP Aspects
```

## 🚀 Installation & Running

### Prerequisites
- Java 17+
- Maven 3.6+
- PostgreSQL (or H2 for development)

### Installation Steps

1. **Set Environment Variables**
   ```bash
   # Windows
   set JWT_SECRET=your-secret-key-here
   
   # Linux/Mac
   export JWT_SECRET=your-secret-key-here
   ```

2. **Configure Database**
   
   Update `application.properties`:
   ```properties
   spring.datasource.url=jdbc:postgresql://localhost:5433/course_db
   spring.datasource.username=postgres
   spring.datasource.password=admin
   ```

3. **Build and Run the Project**
   ```bash
   # Windows
   mvnw.cmd spring-boot:run
   
   # Linux/Mac
   ./mvnw spring-boot:run
   ```

## 📡 API Endpoints

### 🔐 Authentication
| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|---------------|
| POST | `/auth/login` | User login | ❌ |

### 👤 Users
| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|---------------|
| POST | `/users/register` | Register new user | ❌ |
| GET | `/users/me` | Get current user details | ✅ |
| PUT | `/users/me` | Update user details | ✅ |

### 📖 Courses
| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|---------------|
| POST | `/courses` | Create new course | ✅ (ADMIN) |
| GET | `/courses` | Search courses (with Pagination) | ✅ |

### 📝 Enrollments
| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|---------------|
| POST | `/enrollments` | Enroll in course | ✅ |
| GET | `/enrollments/my-courses` | Get my courses | ✅ |
| DELETE | `/enrollments/{courseNum}` | Cancel enrollment | ✅ |

## 📋 Usage Examples

### Register New User
```bash
curl -X POST http://localhost:8080/users/register \
  -H "Content-Type: application/json" \
  -d '{
    "govId": "000000000",
    "firstName": "John",
    "lastName": "Doe",
    "email": "john@example.com",
    "password": "SecurePass123!"
  }'
```

### Login
```bash
curl -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "govId": "000000000",
    "password": "SecurePass123!"
  }'
```

### Enroll in Course (with Token)
```bash
curl -X POST http://localhost:8080/enrollments \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <your-jwt-token>" \
  -d '{
    "courseNumber": "CS101"
  }'
```

## 📚 Swagger Documentation

After running the application, access the API documentation at:
```
http://localhost:8080/swagger-ui.html
```

## 🗄️ Data Model

### User
| Field | Type | Description |
|-------|------|-------------|
| govId | String(9) | Government ID (PK) |
| firstName | String | First name |
| lastName | String | Last name |
| email | String | Email (unique) |
| passwordHash | String | Encrypted password |
| role | Enum | STUDENT / ADMIN |
| createdAt | LocalDateTime | Creation timestamp |
| updatedAt | LocalDateTime | Last update timestamp |

### Course
| Field | Type | Description |
|-------|------|-------------|
| courseNumber | String | Course number (PK) |
| name | String | Course name |
| academicYear | Integer | Academic year |
| startDate | LocalDate | Start date |
| endDate | LocalDate | End date |
| createdAt | LocalDateTime | Creation timestamp |
| updatedAt | LocalDateTime | Last update timestamp |

### Enrollment
| Field | Type | Description |
|-------|------|-------------|
| userId | String | FK to User |
| courseId | String | FK to Course |
| registrationDate | LocalDateTime | Enrollment date |
| grade | Double | Student grade |

## 🔒 Security

- **JWT Authentication** - Token with 24-hour expiration
- **Password Encryption** - BCrypt password hashing
- **Role-Based Access Control** - Permissions based on role

## 🏗️ Architecture & Design Patterns

### 1. 🗂️ Data Initializer
On application startup, `DataInitializer` automatically seeds the database with initial data using `CommandLineRunner`.

**What it does:**
- Creates a default Admin user (`id: 000000000` / `password: admin123`)
- Seeds 25+ sample courses (CS, Math, Physics, English, Business)
- Only runs if data doesn't already exist (idempotent)

**Benefits:**
- Ready-to-use application after first run
- Consistent test data across environments
- No manual database setup required

---

### 2. 🔄 MapStruct Mappers
Using MapStruct for automatic conversion between Entities and DTOs.

**Benefits:**
- **Less Boilerplate Code** - No manual getter/setter mapping
- **Compile-Time Safety** - Errors caught at build time, not runtime
- **Better Readability** - Clean service layer without conversion logic
- **Performance** - Generates plain Java code (no reflection)
- **Selective Mapping** - Easy to ignore sensitive fields (password, timestamps)

---

### 3. 📅 Entity Auditing (createdAt / updatedAt)
All entities inherit from `BaseEntity` which automatically tracks creation and modification timestamps.

**Benefits:**
- **Automatic Timestamps** - No manual `setCreatedAt()` calls needed
- **Audit Trail** - Track when records were created/modified
- **DRY Principle** - Single definition inherited by all entities
- **Immutable Creation Date** - `updatable = false` prevents modification
- **Useful for Debugging** - Easy to identify recent changes

---

### 4. 🚨 Global Exception Handler
Centralized exception handling using `@RestControllerAdvice` for consistent error responses.

**Benefits:**
- **Consistent Error Format** - All errors return the same JSON structure
- **Clean Controllers** - No try-catch blocks in controllers
- **Centralized Logic** - Single place to modify error handling
- **Proper HTTP Status Codes** - Correct codes for each error type

## ⚡ Performance Optimizations

### 1. 📄 Pagination
Using Spring Data `Pageable` for gradual data loading instead of loading all records at once.

**Benefits:**
- Prevents loading thousands of records into memory
- Improves response times
- Reduces database load

---

### 2. 🗃️ Caching
Using Spring Cache to store frequently queried results in memory.

---

### 3. 🔍 Database Indexing
Defined Composite Index on the courses table to improve search and sort performance.

**Benefits:**
- Faster search by course name
- Efficient sorting by start date
- Composite Index supports both fields together

---

### 4. 🎯 JPA Specification (Dynamic Queries)
Using Specification Pattern to build flexible queries with dynamic filters.

**Benefits:**
- Single query instead of multiple queries
- Optional filters - only what's sent enters the query
- Clean and maintainable code

---

### 5. 📝 @Transactional Optimization
Proper use of `@Transactional` with `readOnly = true` for read queries.

**Benefits:**
- Hibernate skips Dirty Checking on reads
- Significant performance improvement
- Prevents accidental modifications

---

### 6. 🚫 Open-In-View Disabled
Disabled the Open Session in View Anti-Pattern to prevent N+1 queries.


**Benefits:**
- Prevents Lazy Loading in Controller layer
- Forces data loading in Service layer only
- Prevents hidden N+1 queries

---

### 7. 📊 AOP Logging
Using Aspect Oriented Programming for automatic logging with execution time measurement.

**Benefits:**
- Automatic logging for all Service layer methods
- Execution time measurement for bottleneck identification
- No manual logging code in each method

---

### 📈 Optimizations Summary

| Technique | Problem Solved | Impact |
|-----------|----------------|--------|
| Pagination | Loading too much data | ⬇️ Memory, ⬆️ Speed |
| Caching | Repeated queries | ⬇️ DB Load, ⬆️ Speed |
| Indexing | Slow searches | ⬆️ Query Speed |
| Specification | Multiple queries | ⬇️ DB Calls |
| readOnly Transaction | Unnecessary Dirty Checking | ⬆️ Performance |
| open-in-view=false | N+1 queries | ⬇️ Hidden Queries |
| AOP Logging | Duplicate code | ⬆️ Maintainability, 📊 Monitoring |

## ⚙️ Additional Configuration

### Environment Variables
| Variable | Description | Default |
|----------|-------------|---------|
| `JWT_SECRET` | Secret key for JWT | (required) |

### application.properties
```properties
# Database
spring.datasource.url=jdbc:postgresql://localhost:5433/course_db
spring.datasource.username=postgres
spring.datasource.password=admin

# JPA
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true

# JWT
application.security.jwt.expiration=86400000
```

## 🧪 Testing

The project includes Unit tests for:
- `AuthServiceTest` - Authentication service tests
- `UserServiceTest` - User service tests
- `EnrollmentServiceTest` - Enrollment service tests

### Run All Tests
```bash
# Windows
mvnw.cmd test

# Linux/Mac
./mvnw test
```

### Run Specific Test Class
```bash
# Run AuthServiceTest only
mvnw.cmd -Dtest=AuthServiceTest test

# Run UserServiceTest only
mvnw.cmd -Dtest=UserServiceTest test

# Run EnrollmentServiceTest only
mvnw.cmd -Dtest=EnrollmentServiceTest test

# Run multiple specific test classes
mvnw.cmd -Dtest=AuthServiceTest,UserServiceTest test
```

### Run Specific Test Method
```bash
# Run a specific test method
mvnw.cmd -Dtest=AuthServiceTest#login_Success test
```

## 📝 Logs

The project uses Logback for log management. Log files are saved in the `logs/` directory.

## 👨‍💻 Developer

**Shavit**
