# RentVideo API - Video Rental System

A RESTful API service built with Spring Boot for managing an online video rental system using JWT authentication, Spring Security, and MySQL.

## Features

- User registration and login with JWT authentication
- Role-based access control (CUSTOMER, ADMIN)
- Video management (CRUD operations)
- Rental management with max 2 active rentals per user
- Comprehensive error handling

## Architecture

The system uses a layered architecture:
- **Controllers**: REST endpoints with security annotations
- **Services**: Business logic and validation
- **Repositories**: Data access via Spring Data JPA
- **Entities**: JPA-mapped database entities
- **DTOs**: Request/response data transfer objects
- **Security**: JWT token generation and validation with Spring Security

## Technology Stack

- Spring Boot 3.1.5 | Java 17 | Maven
- MySQL 8.0 for persistence
- JWT (JJWT 0.12.3) for authentication  
- BCrypt for password hashing
- Spring Security 6.1+ for authorization
- JUnit 5 + Mockito for testing
- H2 in-memory database for test environment

## Setup

### Requirements
- Java 17+
- Maven 3.6+
- MySQL 8.0+

### Database
Create MySQL database:
```sql
CREATE DATABASE rentvideo_db;
```

### Configuration
Edit `src/main/resources/application.properties`:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/rentvideo_db
spring.datasource.username=root
spring.datasource.password=your_password
```

### Build & Run
```bash
mvn clean install
mvn spring-boot:run
```

Application runs on `http://localhost:8080`

## API Endpoints

### Authentication

#### Register User
- **POST** `/api/auth/register`
- **Access**: Public
- **Request Body**:
```json
{
  "email": "user@example.com",
  "password": "password123",
  "firstName": "John",
  "lastName": "Doe",
  "role": "CUSTOMER"
}
```
- **Response**: 201 Created
```json
{
  "token": "eyJhbGciOiJIUzUxMiJ9...",
  "email": "user@example.com",
  "role": "CUSTOMER",
  "message": "User registered successfully"
}
```

#### Login User
- **URL**: `POST /api/auth/login`
- **Access**: Public
- **Request Body**:
```json
{
  "email": "user@example.com",
  "password": "password123"
}
```
- **Response**: 200 OK
```json
{
  "token": "eyJhbGciOiJIUzUxMiJ9...",
  "email": "user@example.com",
  "role": "CUSTOMER",
  "message": "Login successful"
}
```

### Video Endpoints

#### Get All Available Videos
- **URL**: `GET /api/videos`
- **Access**: Authenticated Users
- **Response**: 200 OK
```json
[
  {
    "id": 1,
    "title": "The Matrix",
    "director": "The Wachowskis",
    "genre": "Sci-Fi",
    "availableForRent": true,
    "createdAt": "2024-01-15T10:30:00",
    "updatedAt": "2024-01-15T10:30:00"
  }
]
```

#### Get Video by ID
- **URL**: `GET /api/videos/{videoId}`
- **Access**: Authenticated Users
- **Response**: 200 OK

#### Create Video (Admin Only)
- **URL**: `POST /api/admin/videos/create`
- **Access**: ADMIN
- **Request Body**:
```json
{
  "title": "Inception",
  "director": "Christopher Nolan",
  "genre": "Sci-Fi"
}
```
- **Response**: 201 Created

#### Update Video (Admin Only)
- **URL**: `PUT /api/admin/videos/{videoId}/update`
- **Access**: ADMIN
- **Request Body**:
```json
{
  "title": "Inception",
  "director": "Christopher Nolan",
  "genre": "Sci-Fi"
}
```
- **Response**: 200 OK

#### Delete Video (Admin Only)
- **URL**: `DELETE /api/admin/videos/{videoId}/delete`
- **Access**: ADMIN
- **Response**: 200 OK
```json
{
  "message": "Video deleted successfully"
}
```

### Rental Endpoints

#### Rent a Video
- **URL**: `POST /api/videos/{videoId}/rent`
- **Access**: Authenticated Users
- **Headers**: `Authorization: Bearer {token}`
- **Response**: 201 Created
```json
{
  "id": 1,
  "userId": 1,
  "videoId": 1,
  "videoTitle": "The Matrix",
  "rentalDate": "2024-01-20T14:30:00",
  "returnDate": null,
  "isActive": true
}
```

#### Return a Video
- **URL**: `POST /api/rentals/{rentalId}/return`
- **Access**: Authenticated Users
- **Headers**: `Authorization: Bearer {token}`
- **Response**: 200 OK
```json
{
  "id": 1,
  "userId": 1,
  "videoId": 1,
  "videoTitle": "The Matrix",
  "rentalDate": "2024-01-20T14:30:00",
  "returnDate": "2024-01-25T10:15:00",
  "isActive": false
}
```

#### Get Active Rentals
- **URL**: `GET /api/rentals/active`
- **Access**: Authenticated Users
- **Headers**: `Authorization: Bearer {token}`
- **Response**: 200 OK (List of active rentals)

#### Get All Rentals
- **URL**: `GET /api/rentals`
- **Access**: Authenticated Users
- **Headers**: `Authorization: Bearer {token}`
- **Response**: 200 OK (List of all rentals - active and returned)

#### Get Rental by ID
- **URL**: `GET /api/rentals/{rentalId}`
- **Access**: Authenticated Users
- **Headers**: `Authorization: Bearer {token}`
- **Response**: 200 OK

## Error Responses

### 404 Not Found
```json
{
  "status": 404,
  "message": "Video not found with id: 999"
}
```

### 409 Conflict (Duplicate Email)
```json
{
  "status": 409,
  "message": "Email already registered: user@example.com"
}
```

### 400 Bad Request (Rental Limit Exceeded)
```json
{
  "status": 400,
  "message": "User has reached maximum active rentals limit of 2"
}
```

### 401 Unauthorized (Invalid Token)
```json
{
  "status": 401,
  "message": "Unauthorized access"
}
```

### 403 Forbidden (Insufficient Permissions)
```json
{
  "status": 403,
  "message": "Forbidden - Admin access required"
}
```

## Running Tests

Run all unit tests:
```bash
mvn test
```

Run specific test class:
```bash
mvn test -Dtest=UserServiceTest
```

Run with coverage:
```bash
mvn test jacoco:report
```

## Project Structure

```
src/
├── main/
│   ├── java/com/rentvideo/
│   │   ├── RentVideoApplication.java
│   │   ├── controller/
│   │   │   ├── AuthController.java
│   │   │   ├── VideoController.java
│   │   │   └── RentalController.java
│   │   ├── service/
│   │   │   ├── UserService.java
│   │   │   ├── VideoService.java
│   │   │   └── RentalService.java
│   │   ├── repository/
│   │   │   ├── UserRepository.java
│   │   │   ├── VideoRepository.java
│   │   │   └── RentalRepository.java
│   │   ├── entity/
│   │   │   ├── User.java
│   │   │   ├── Video.java
│   │   │   ├── Rental.java
│   │   │   └── UserRole.java
│   │   ├── dto/
│   │   │   ├── AuthRequest.java
│   │   │   ├── AuthResponse.java
│   │   │   ├── RegisterRequest.java
│   │   │   ├── VideoDTO.java
│   │   │   ├── VideoRequest.java
│   │   │   └── RentalDTO.java
│   │   ├── security/
│   │   │   ├── JwtTokenProvider.java
│   │   │   └── JwtAuthenticationFilter.java
│   │   ├── config/
│   │   │   └── SecurityConfig.java
│   │   └── exception/
│   │       ├── GlobalExceptionHandler.java
│   │       ├── ErrorResponse.java
│   │       ├── ResourceNotFoundException.java
│   │       ├── DuplicateEmailException.java
│   │       └── RentalLimitExceededException.java
│   └── resources/
│       └── application.properties
├── test/
│   └── java/com/rentvideo/service/
│       ├── UserServiceTest.java
│       ├── VideoServiceTest.java
│       └── RentalServiceTest.java
└── pom.xml
```

## Testing with Postman

1. **Register a User**:
   - Method: POST
   - URL: `http://localhost:8080/api/auth/register`
   - Body (JSON): 
   ```json
   {
     "email": "customer@example.com",
     "password": "password123",
     "firstName": "John",
     "lastName": "Doe"
   }
   ```

2. **Login**:
   - Method: POST
   - URL: `http://localhost:8080/api/auth/login`
   - Body (JSON):
   ```json
   {
     "email": "customer@example.com",
     "password": "password123"
   }
   ```

3. **Create Video (as Admin)**:
   - Method: POST
   - URL: `http://localhost:8080/api/admin/videos/create`
   - Headers: `Authorization: Bearer {token_from_admin_login}`
   - Body (JSON):
   ```json
   {
     "title": "The Matrix",
     "director": "The Wachowskis",
     "genre": "Sci-Fi"
   }
   ```

4. **Get All Videos**:
   - Method: GET
   - URL: `http://localhost:8080/api/videos`
   - Headers: `Authorization: Bearer {token}`

5. **Rent a Video**:
   - Method: POST
   - URL: `http://localhost:8080/api/videos/1/rent`
   - Headers: `Authorization: Bearer {token}`

6. **Return a Video**:
   - Method: POST
   - URL: `http://localhost:8080/api/rentals/1/return`
   - Headers: `Authorization: Bearer {token}`

## Security Considerations

1. **JWT Secret**: The JWT secret key is configurable in `application.properties`. For production, use a strong, environment-specific secret.
2. **Password Encoding**: All passwords are hashed using BCrypt with salt.
3. **CSRF Protection**: Disabled for stateless JWT-based API (CSRF is not applicable for stateless APIs).
4. **Role-based Access Control**: Configured using Spring Security's `@PreAuthorize` annotation.
5. **Token Expiration**: JWT tokens expire after 24 hours (configurable).

## Future Enhancements

1. Implement refresh token mechanism
2. Add rating and review system for videos
3. Implement rental duration and late fees
4. Add video recommendations based on user history
5. Implement full-text search for videos
6. Add pagination to video browsing
7. Implement admin dashboard with rental statistics
8. Add email notifications for rental confirmations
9. Implement two-factor authentication
10. Add API rate limiting

## Support

For issues or questions, please refer to the Spring Boot documentation:
- [Spring Boot](https://spring.io/projects/spring-boot)
- [Spring Security](https://spring.io/projects/spring-security)
- [Spring Data JPA](https://spring.io/projects/spring-data-jpa)

## License

This project is open source and available under the MIT License.
