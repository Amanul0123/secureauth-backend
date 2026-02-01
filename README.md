# Secure Authentication System - Backend

A robust Java Spring Boot backend for user authentication with email confirmation, 2FA, and session management.

## Features

- ✅ User Registration with Email Confirmation
- ✅ Two-Factor Authentication (2FA) via Email
- ✅ Session Management with JWT Tokens
- ✅ Password Encryption (BCrypt)
- ✅ Data Encryption (AES) for sensitive information
- ✅ Profile Management
- ✅ RESTful API
- ✅ MySQL Database Integration
- ✅ CORS Configuration
- ✅ Input Validation

## Tech Stack

- **Java 17**
- **Spring Boot 3.1.5**
- **Spring Security**
- **Spring Data JPA**
- **MySQL 8.0**
- **JWT (JSON Web Tokens)**
- **Maven**
- **Lombok**

## Quick Start

1. **Prerequisites:**
   - Java JDK 17+
   - Maven
   - MySQL Server
   - Eclipse IDE

2. **Import Project:**
   ```bash
   File → Import → Maven → Existing Maven Projects
   ```

3. **Configure Database:**
   - Create database: `secure_auth_db`
   - Update `application.properties` with MySQL credentials

4. **Configure Email:**
   - Update `application.properties` with Gmail credentials
   - Use Gmail App Password (not regular password)

5. **Run Application:**
   ```bash
   mvn spring-boot:run
   ```
   Or run `SecureAuthApplication.java` in Eclipse

## API Endpoints

### Authentication (`/api/auth`)

- `POST /register` - Register new user
- `GET /confirm-email` - Confirm email with token
- `POST /login` - Login and send 2FA code
- `POST /verify-2fa` - Verify 2FA code
- `POST /resend-2fa` - Resend 2FA code
- `POST /logout` - Logout user

### User Management (`/api/user`)

- `GET /profile` - Get user profile (Auth required)
- `PUT /profile` - Update user profile (Auth required)

## Configuration

Edit `src/main/resources/application.properties`:

```properties
# Database
spring.datasource.password=YOUR_MYSQL_PASSWORD

# Email
spring.mail.username=YOUR_GMAIL
spring.mail.password=YOUR_APP_PASSWORD

# Security Keys (change in production!)
app.jwt.secret=YOUR_SECRET_KEY
app.encryption.key=YOUR_ENCRYPTION_KEY
```

## Database Schema

Tables are auto-created on first run:
- `users` - User information
- `sessions` - Active sessions

## Security Features

- Password hashing with BCrypt
- Phone number encryption with AES
- JWT token authentication
- Session expiration handling
- Email verification
- Time-limited 2FA codes

## Development

### Build
```bash
mvn clean install
```

### Test
```bash
mvn test
```

### Run
```bash
mvn spring-boot:run
```

## License

MIT License

## Support

For detailed setup instructions, see `SETUP_GUIDE.md`
