# Video Rental System - Setup & Running Guide

## Quick Start

### 1. Prerequisites
- Java 17+ installed
- Maven 3.6+ installed
- MySQL 8.0+ installed and running
- Git (optional)

### 2. Database Setup

1. Open MySQL command line or MySQL Workbench
2. Run the SQL commands from `database-schema.sql`:
   ```bash
   mysql -u root -p < database-schema.sql
   ```
   Or copy-paste the contents into MySQL client

3. Verify database creation:
   ```sql
   USE rentvideo_db;
   SHOW TABLES;
   ```

### 3. Configure Application

Edit `src/main/resources/application.properties` with your MySQL credentials:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/rentvideo_db
spring.datasource.username=root
spring.datasource.password=your_password
```

### 4. Build Application

```bash
mvn clean install
```

This will:
- Download all dependencies
- Compile the source code
- Run unit tests
- Create JAR file

### 5. Run Application

#### Option 1: Using Maven
```bash
mvn spring-boot:run
```

#### Option 2: Using Java
```bash
java -jar target/rent-video-api-1.0.0.jar
```

The application will start on: `http://localhost:8080`

You should see:
```
RentVideoApplication has started successfully
```

## Accessing the API

### Check API Health
```bash
curl http://localhost:8080/api/videos
# This will return 401 Unauthorized (expected, requires token)
```

### Register as Admin (one-time setup)
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "email": "admin@example.com",
    "password": "adminpass123",
    "firstName": "Admin",
    "lastName": "User",
    "role": "ADMIN"
  }'
```

Response:
```json
{
  "token": "eyJhbGciOiJIUzUxMiJ9...",
  "email": "admin@example.com",
  "role": "ADMIN",
  "message": "User registered successfully"
}
```

### Login as Admin
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "admin@example.com",
    "password": "adminpass123"
  }'
```

Save the token from response.

### Create a Video (Admin Only)
```bash
curl -X POST http://localhost:8080/api/admin/videos/create \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_TOKEN_HERE" \
  -d '{
    "title": "The Matrix",
    "director": "Lana Wachowski",
    "genre": "Sci-Fi"
  }'
```

### Register as Customer
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "email": "customer@example.com",
    "password": "customerpass123",
    "firstName": "John",
    "lastName": "Doe"
  }'
```

### Browse Videos (Authenticated)
```bash
curl http://localhost:8080/api/videos \
  -H "Authorization: Bearer YOUR_CUSTOMER_TOKEN_HERE"
```

### Rent a Video
```bash
curl -X POST http://localhost:8080/api/videos/1/rent \
  -H "Authorization: Bearer YOUR_CUSTOMER_TOKEN_HERE"
```

Response:
```json
{
  "id": 1,
  "userId": 2,
  "videoId": 1,
  "videoTitle": "The Matrix",
  "rentalDate": "2024-01-20T14:30:00",
  "returnDate": null,
  "isActive": true
}
```

### View Active Rentals
```bash
curl http://localhost:8080/api/rentals/active \
  -H "Authorization: Bearer YOUR_CUSTOMER_TOKEN_HERE"
```

### Return a Video
```bash
curl -X POST http://localhost:8080/api/rentals/1/return \
  -H "Authorization: Bearer YOUR_CUSTOMER_TOKEN_HERE"
```

## Running Tests

### Run All Tests
```bash
mvn test
```

### Run Specific Test Class
```bash
mvn test -Dtest=UserServiceTest
```

### Run Tests with Coverage
```bash
mvn test jacoco:report
# Coverage report will be in: target/site/jacoco/index.html
```

## Troubleshooting

### Issue: MySQL Connection Refused
- Check MySQL is running: `mysql -u root -p -e "SELECT 1;"`
- Verify credentials in `application.properties`
- Check MySQL is listening on port 3306

### Issue: Port 8080 Already in Use
- Change port in `application.properties`: `server.port=8081`
- Or kill process using port 8080

### Issue: Build Fails with Dependency Errors
```bash
mvn clean install -U  # Update dependencies
```

### Issue: Tests Fail
- H2 database is used for testing (in-memory)
- Ensure application-test.properties exists
- Run tests: `mvn clean test`

### Issue: JWT Token Issues
- Token includes email and role
- Token expires in 24 hours (configurable)
- Include `Authorization: Bearer <token>` in request headers
- Check for typos in token or Bearer prefix

## Important API Notes

### Authentication
- All protected endpoints require `Authorization: Bearer {token}` header
- Token obtained from `/api/auth/register` or `/api/auth/login`
- Token valid for 24 hours

### Rental Limits
- Maximum 2 active rentals per user
- Attempting third rental will fail with 400 error
- Must return a video before renting a new one

### Admin Operations
- Video creation, update, delete require ADMIN role
- Only ADMIN can manage videos
- CUSTOMER can only browse and rent

### Error Codes
- 401: Unauthorized (missing/invalid token)
- 403: Forbidden (insufficient permissions)
- 404: Not Found (resource doesn't exist)
- 409: Conflict (duplicate email)
- 400: Bad Request (rental limit exceeded)
- 500: Internal Server Error

## Project Structure Summary

```
Project-Rental/
├── pom.xml                          # Maven configuration
├── README.md                        # Full documentation
├── database-schema.sql             # Database initialization
├── .gitignore                      # Git ignore rules
├── src/
│   ├── main/
│   │   ├── java/com/rentvideo/
│   │   │   ├── RentVideoApplication.java
│   │   │   ├── controller/         # REST Controllers
│   │   │   ├── service/            # Business Logic
│   │   │   ├── repository/         # Data Access
│   │   │   ├── entity/             # Database Models
│   │   │   ├── dto/                # Data Transfer Objects
│   │   │   ├── security/           # JWT & Security
│   │   │   ├── config/             # Spring Configuration
│   │   │   └── exception/          # Exception Handling
│   │   └── resources/
│   │       ├── application.properties       # Main config
│   │       └── application-test.properties  # Test config
│   └── test/
│       └── java/com/rentvideo/service/
│           ├── UserServiceTest.java
│           ├── VideoServiceTest.java
│           └── RentalServiceTest.java
```

## Design Decisions

### Why JWT?
- Stateless authentication
- Scalable for microservices
- No session storage needed
- Works perfectly for REST APIs

### Why Two Roles?
- CUSTOMER: Can browse and rent videos
- ADMIN: Can manage video catalog
- Simple but extensible design

### Why 2 Active Rentals?
- Balanced constraint (not too restrictive)
- Encourages video returns
- Prevents excessive hoarding

### Why MySQL?
- Relational model perfect for entities
- Strong consistency
- Proven scalability and reliability

## Next Steps

1. Start the application
2. Create admin and customer accounts
3. Add videos as admin
4. Rent videos as customer
5. Test API endpoints
6. Run unit tests
7. Explore code and customize as needed

Enjoy your video rental system!
