# Gradle CRUD Project

A simple RESTful CRUD (Create, Read, Update, Delete) application built with Java, Gradle, and Spring Boot. This project
provides a complete Book management API with comprehensive test coverage.

## Table of Contents

- [Features](#features)
- [Prerequisites](#prerequisites)
- [Project Structure](#project-structure)
- [Getting Started](#getting-started)
- [API Endpoints](#api-endpoints)
- [Running Tests](#running-tests)
- [Code Coverage](#code-coverage)
- [Build and Run](#build-and-run)
    - [Docker Commands](#docker-commands)
    - [Gradle Commands](#gradle-commands)
- [Configuration](#configuration)
- [Technologies Used](#technologies-used)

## Features

- ✅ Full CRUD operations for Book management
- ✅ RESTful API with JSON responses
- ✅ Input validation and error handling
- ✅ Comprehensive unit and integration tests
- ✅ Code coverage reporting (SonarQube compatible)
- ✅ H2 in-memory database for development
- ✅ Spring Boot auto-configuration

## Prerequisites

Before you begin, ensure you have the following installed:

- **Java 17** or higher
- **Gradle 7.0+** or higher (or use the Gradle Wrapper)
- **Make** (optional, for using Makefile commands)

Verify your installation:

```bash
java -version
gradle -version
```

## Project Structure

```
gradle-crud-project/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/brainstation23/qms/
│   │   │       ├── Application.java          # Main Spring Boot application
│   │   │       ├── controller/
│   │   │       │   └── BookController.java   # REST API endpoints
│   │   │       ├── model/
│   │   │       │   └── Book.java             # Book entity
│   │   │       ├── repository/
│   │   │       │   └── BookRepository.java   # Data access layer
│   │   │       └── service/
│   │   │           └── BookService.java      # Business logic layer
│   │   └── resources/
│   │       └── application.properties        # Application configuration
│   └── test/
│       └── java/
│           └── com/brainstation23/qms/
│               ├── controller/
│               │   └── BookControllerTest.java
│               ├── model/
│               │   └── BookTest.java
│               └── service/
│                   └── BookServiceTest.java
├── build.gradle                                # Gradle configuration
├── settings.gradle                             # Gradle settings
├── Makefile                                    # Build automation
├── sonar-project.properties                    # SonarQube configuration
└── README.md                                   # This file
```

### Quick Start with Docker

```bash
docker-compose up --build
```

The application will be available at `http://localhost:8081`.

### Local Development Setup

### 1. Clone the Repository

```bash
git clone <repository-url>
cd gradle-crud-project
```

### 2. Build the Project

Using Makefile:

```bash
make build
```

Or using Gradle directly:

```bash
./gradlew build -x test
```

### 3. Run the Application

Using Makefile:

```bash
make run
```

Or using Gradle directly:

```bash
./gradlew bootRun
```

The application will start on `http://localhost:8080`

### 4. Access H2 Console (Optional)

For database inspection during development:

- URL: `http://localhost:8080/h2-console`
- JDBC URL: `jdbc:h2:mem:testdb`
- Username: `sa`
- Password: (leave empty)

## API Endpoints

All endpoints are prefixed with `/api/books`

### List All Books

**GET** `/api/books`

**Response:**

```json
{
  "books": [
    {
      "id": 1,
      "title": "The Great Gatsby",
      "author": "F. Scott Fitzgerald",
      "isbn": "9780743273565",
      "publishedDate": "1925-04-10",
      "pages": 180,
      "createdAt": "2024-01-01T10:00:00",
      "updatedAt": "2024-01-01T10:00:00"
    }
  ]
}
```

### Get Book by ID

**GET** `/api/books/{id}`

**Response (200 OK):**

```json
{
  "id": 1,
  "title": "The Great Gatsby",
  "author": "F. Scott Fitzgerald",
  "isbn": "9780743273565",
  "publishedDate": "1925-04-10",
  "pages": 180,
  "createdAt": "2024-01-01T10:00:00",
  "updatedAt": "2024-01-01T10:00:00"
}
```

**Response (404 Not Found):**

```json
{
  "error": "Book not found"
}
```

### Create a Book

**POST** `/api/books`

**Request Body:**

```json
{
  "title": "1984",
  "author": "George Orwell",
  "isbn": "9780451524935",
  "publishedDate": "1949-06-08",
  "pages": 328
}
```

**Response (201 Created):**

```json
{
  "id": 2,
  "title": "1984",
  "author": "George Orwell",
  "isbn": "9780451524935",
  "publishedDate": "1949-06-08",
  "pages": 328,
  "createdAt": "2024-01-01T10:05:00",
  "updatedAt": "2024-01-01T10:05:00"
}
```

**Response (400 Bad Request):**

```json
{
  "error": "Book with ISBN 9780451524935 already exists"
}
```

### Update a Book

**PUT** `/api/books/{id}`

**Request Body:**

```json
{
  "title": "1984 (Updated)",
  "author": "George Orwell",
  "isbn": "9780451524935",
  "publishedDate": "1949-06-08",
  "pages": 350
}
```

**Response (200 OK):**

```json
{
  "id": 2,
  "title": "1984 (Updated)",
  "author": "George Orwell",
  "isbn": "9780451524935",
  "publishedDate": "1949-06-08",
  "pages": 350,
  "createdAt": "2024-01-01T10:05:00",
  "updatedAt": "2024-01-01T10:10:00"
}
```

### Delete a Book

**DELETE** `/api/books/{id}`

**Response (204 No Content):**

```json
{
  "message": "Book deleted successfully"
}
```

## Running Tests

### Run All Tests

Using Makefile:

```bash
make test
```

Or using Gradle directly:

```bash
./gradlew test
```

### Run Specific Test Class

```bash
./gradlew test --tests BookControllerTest
```

## Code Coverage

### Generate Coverage Report

Using Makefile:

```bash
make coverage
```

Or using Gradle directly:

```bash
./gradlew test jacocoTestReport
```

This will generate:

- **XML Report** (SonarQube format): `build/reports/jacoco/test/jacoco.xml`
- **HTML Report**: `build/reports/jacoco/test/html/index.html`

### View Coverage Report

Open the HTML report in your browser:

```bash
# On Linux/Mac
xdg-open build/reports/jacoco/test/html/index.html

# Or navigate to the file manually
```

The coverage report includes:

- Line coverage
- Branch coverage
- Method coverage
- Class coverage

### Docker Commands

```bash
# Build and start
docker-compose up --build

# Start in background
docker-compose up -d

# Stop containers
docker-compose down
```

### Gradle Commands

```bash
# Build
./gradlew build

# Run tests
./gradlew test

# Generate coverage
./gradlew test jacocoTestReport

# Run application
./gradlew bootRun

# Clean
./gradlew clean
```

## Configuration

### Application Properties

The application configuration is located in `src/main/resources/application.properties`:

```properties
# Server Configuration
server.port=8080
# Database Configuration (H2 In-Memory)
spring.datasource.url=jdbc:h2:mem:testdb
spring.datasource.username=sa
spring.datasource.password=
# JPA Configuration
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
# H2 Console
spring.h2.console.enabled=true
spring.h2.console.path=/h2-console
```

### Changing Database

To use a different database (e.g., PostgreSQL, MySQL), update the dependencies in `build.gradle` and modify
`application.properties` accordingly.

## Technologies Used

- **Java 17** - Programming language
- **Spring Boot 3.2.0** - Application framework
- **Spring Data JPA** - Data persistence
- **H2 Database** - In-memory database
- **Gradle** - Build and dependency management
- **JUnit 5** - Testing framework
- **Mockito** - Mocking framework
- **JaCoCo** - Code coverage tool
- **Jakarta Validation** - Input validation

## Example API Usage

### Using cURL

```bash
# Create a book
curl -X POST http://localhost:8080/api/books \
  -H "Content-Type: application/json" \
  -d '{
    "title": "The Catcher in the Rye",
    "author": "J.D. Salinger",
    "isbn": "9780316769488",
    "publishedDate": "1951-07-16",
    "pages": 234
  }'

# Get all books
curl http://localhost:8080/api/books

# Get book by ID
curl http://localhost:8080/api/books/1

# Update a book
curl -X PUT http://localhost:8080/api/books/1 \
  -H "Content-Type: application/json" \
  -d '{
    "title": "The Catcher in the Rye (Updated)",
    "author": "J.D. Salinger",
    "isbn": "9780316769488",
    "publishedDate": "1951-07-16",
    "pages": 250
  }'

# Delete a book
curl -X DELETE http://localhost:8080/api/books/1
```

## Validation Rules

The Book entity enforces the following validation rules:

- **title**: Required, max 200 characters
- **author**: Required, max 100 characters
- **isbn**: Required, 10-13 characters, must be unique
- **publishedDate**: Required, valid date
- **pages**: Required, minimum 1

## Error Handling

The API returns appropriate HTTP status codes:

- `200 OK` - Successful GET/PUT request
- `201 Created` - Successful POST request
- `204 No Content` - Successful DELETE request
- `400 Bad Request` - Validation error or invalid input
- `404 Not Found` - Resource not found

## License

This project is part of the BrainStation23 QMS project.

## Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Add tests for new functionality
5. Ensure all tests pass and coverage is maintained
6. Submit a pull request

## Support

For issues and questions, please contact the development team.
