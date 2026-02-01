# JAVA BACKEND SETUP GUIDE

## Prerequisites

### Required Software
1. **Java Development Kit (JDK) 17 or higher**
   - Download from: https://www.oracle.com/java/technologies/downloads/
   - Or use OpenJDK: https://adoptium.net/

2. **Eclipse IDE for Java Developers**
   - Download from: https://www.eclipse.org/downloads/

3. **Apache Maven** (usually bundled with Eclipse)
   - Standalone download: https://maven.apache.org/download.cgi

4. **MySQL Server and MySQL Workbench**
   - Download from: https://dev.mysql.com/downloads/installer/

## Installation Steps

### STEP 1: Install Java JDK

1. Download and install JDK 17 or higher
2. Set JAVA_HOME environment variable:
   - **Windows:**
     - Right-click "This PC" → Properties → Advanced System Settings
     - Environment Variables → New (System Variable)
     - Variable name: `JAVA_HOME`
     - Variable value: `C:\Program Files\Java\jdk-17` (your JDK path)
     - Add to PATH: `%JAVA_HOME%\bin`
   
   - **Mac/Linux:**
     ```bash
     export JAVA_HOME=/Library/Java/JavaVirtualMachines/jdk-17.jdk/Contents/Home
     export PATH=$JAVA_HOME/bin:$PATH
     ```

3. Verify installation:
   ```bash
   java -version
   javac -version
   ```

### STEP 2: Install Eclipse IDE

1. Download Eclipse IDE for Java Developers
2. Extract and run the installer
3. Select workspace location
4. Install recommended plugins if prompted

### STEP 3: Install MySQL

1. Download MySQL Installer
2. Choose "Developer Default" or "Server Only"
3. During installation:
   - Set root password (REMEMBER THIS!)
   - Use default port: 3306
   - Configure MySQL as a Windows Service (auto-start)
4. Install MySQL Workbench (included in installer)

### STEP 4: Setup Gmail for Email Service

#### Enable 2-Step Verification
1. Go to: https://myaccount.google.com/security
2. Click "2-Step Verification"
3. Follow the setup process

#### Generate App Password
1. Go to: https://myaccount.google.com/apppasswords
2. Select "Mail" and "Other (Custom name)"
3. Name it "Secure Auth Backend"
4. Click "Generate"
5. **COPY THE 16-CHARACTER PASSWORD** (you'll need this!)

### STEP 5: Extract and Import Backend Project

1. Extract `secure-auth-backend-complete.zip` to your desired location
2. Open Eclipse
3. Go to: **File → Import**
4. Select: **Maven → Existing Maven Projects**
5. Click "Next"
6. Browse to the extracted `secure-auth-backend-complete` folder
7. Select the project (pom.xml should be detected)
8. Click "Finish"

Eclipse will automatically download all dependencies (this may take several minutes).

### STEP 6: Configure application.properties

1. In Eclipse, navigate to:
   ```
   src/main/resources/application.properties
   ```

2. Update these CRITICAL values:

   ```properties
   # MySQL Password (from your MySQL installation)
   spring.datasource.password=YOUR_MYSQL_ROOT_PASSWORD
   
   # Gmail Settings
   spring.mail.username=your.email@gmail.com
   spring.mail.password=YOUR_16_CHAR_APP_PASSWORD
   
   # Keep these as default or customize
   app.email.from=noreply@secureauth.com
   app.base.url=http://localhost:3000
   ```

3. Save the file

### STEP 7: Create MySQL Database

1. Open MySQL Workbench
2. Connect to your local MySQL server (use root password)
3. Open a new SQL tab
4. Run this command:

   ```sql
   CREATE DATABASE IF NOT EXISTS secure_auth_db;
   ```

5. Verify:
   ```sql
   SHOW DATABASES;
   ```

You should see `secure_auth_db` in the list.

**Note:** The tables will be created automatically by Spring Boot when you run the application (thanks to `spring.jpa.hibernate.ddl-auto=update`).

### STEP 8: Build the Project

1. In Eclipse, right-click on the project
2. Select: **Run As → Maven build...**
3. In "Goals" field, enter: `clean install`
4. Click "Run"

Wait for the build to complete. You should see "BUILD SUCCESS" in the console.

### STEP 9: Run the Application

#### Option 1: Run from Eclipse (Recommended)

1. Navigate to:
   ```
   src/main/java/com/secureauth/SecureAuthApplication.java
   ```

2. Right-click on the file
3. Select: **Run As → Java Application**

#### Option 2: Run from Command Line

```bash
cd path/to/secure-auth-backend-complete
mvn spring-boot:run
```

### STEP 10: Verify Application is Running

You should see output similar to:

```
  .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_\__, | / / / /
 =========|_|==============|___/=/_/_/_/
 :: Spring Boot ::                (v3.1.5)

...
Started SecureAuthApplication in X.XXX seconds
```

The application is now running on: **http://localhost:8080**

## Testing the Backend

### Test with Browser or Postman

#### 1. Test Health (Optional - if you add a health endpoint)
```
GET http://localhost:8080/api/auth/test
```

#### 2. Test Registration
```
POST http://localhost:8080/api/auth/register
Content-Type: application/json

{
    "firstName": "John",
    "lastName": "Doe",
    "email": "john.doe@example.com",
    "password": "password123",
    "phoneNumber": "1234567890"
}
```

Check your email for the confirmation link!

## Project Structure

```
secure-auth-backend-complete/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/
│   │   │       └── secureauth/
│   │   │           ├── SecureAuthApplication.java    # Main entry point
│   │   │           ├── config/
│   │   │           │   ├── SecurityConfig.java       # Spring Security config
│   │   │           │   └── CorsConfig.java          # CORS configuration
│   │   │           ├── controller/
│   │   │           │   ├── AuthController.java      # Authentication endpoints
│   │   │           │   └── UserController.java      # User management endpoints
│   │   │           ├── dto/
│   │   │           │   ├── RegisterRequest.java     # Registration request DTO
│   │   │           │   ├── LoginRequest.java        # Login request DTO
│   │   │           │   ├── UpdateProfileRequest.java # Update profile DTO
│   │   │           │   └── UserResponse.java        # User response DTO
│   │   │           ├── model/
│   │   │           │   ├── User.java               # User entity
│   │   │           │   └── Session.java            # Session entity
│   │   │           ├── repository/
│   │   │           │   ├── UserRepository.java     # User data access
│   │   │           │   └── SessionRepository.java  # Session data access
│   │   │           ├── service/
│   │   │           │   ├── UserService.java        # Business logic
│   │   │           │   ├── EmailService.java       # Email functionality
│   │   │           │   └── EncryptionService.java  # Data encryption
│   │   │           └── util/
│   │   │               └── JwtUtil.java            # JWT token utilities
│   │   └── resources/
│   │       └── application.properties              # Application configuration
│   └── test/
│       └── java/
└── pom.xml                                        # Maven dependencies
```

## API Endpoints

### Authentication Endpoints (localhost:8080/api/auth)

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/register` | Register new user |
| GET | `/confirm-email?token=xxx` | Confirm email address |
| POST | `/login` | Initiate login (sends 2FA) |
| POST | `/verify-2fa` | Verify 2FA code |
| POST | `/resend-2fa` | Resend 2FA code |
| POST | `/logout` | Logout user |

### User Endpoints (localhost:8080/api/user)

| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|---------------|
| GET | `/profile` | Get user profile | Yes |
| PUT | `/profile` | Update user profile | Yes |

## Configuration Files

### application.properties

Key configurations:

```properties
# Server
server.port=8080                    # Backend port

# Database
spring.datasource.url=...           # MySQL connection URL
spring.datasource.username=root     # MySQL username
spring.datasource.password=...      # MySQL password

# Email
spring.mail.username=...            # Gmail address
spring.mail.password=...            # Gmail app password

# Security
app.jwt.secret=...                  # JWT signing key
app.encryption.key=...              # Data encryption key
```

## Troubleshooting

### Issue 1: Port 8080 Already in Use

**Solution:**
- Change port in `application.properties`:
  ```properties
  server.port=8081
  ```
- Also update frontend proxy in `package.json`

### Issue 2: Cannot Connect to MySQL

**Error:** `Communications link failure`

**Solutions:**
1. Verify MySQL is running:
   - Windows: Check Services (services.msc) → MySQL80
   - Mac: `brew services list`
   - Linux: `sudo systemctl status mysql`

2. Check credentials in `application.properties`

3. Verify database exists:
   ```sql
   SHOW DATABASES;
   ```

4. Check port 3306 is accessible

### Issue 3: Maven Build Fails

**Solutions:**
1. Update Maven:
   - Right-click project → Maven → Update Project
   - Check "Force Update"

2. Clean and rebuild:
   ```bash
   mvn clean install -U
   ```

3. Delete `.m2` repository cache:
   - Windows: `C:\Users\YourName\.m2\repository`
   - Mac/Linux: `~/.m2/repository`

### Issue 4: Email Not Sending

**Error:** `Authentication failed`

**Solutions:**
1. Verify 2-Step Verification is enabled
2. Use App Password, NOT your regular Gmail password
3. Check spam folder
4. Verify Gmail allows "Less secure app access" (if needed)
5. Try different SMTP settings:
   ```properties
   spring.mail.host=smtp.gmail.com
   spring.mail.port=587
   spring.mail.properties.mail.smtp.starttls.enable=true
   ```

### Issue 5: Lombok Not Working

**Error:** Cannot find symbol for getters/setters

**Solutions:**
1. Install Lombok in Eclipse:
   - Download lombok.jar from: https://projectlombok.org/download
   - Run: `java -jar lombok.jar`
   - Select Eclipse installation
   - Click "Install/Update"

2. Restart Eclipse

### Issue 6: Tables Not Created

**Solutions:**
1. Check `application.properties`:
   ```properties
   spring.jpa.hibernate.ddl-auto=update
   ```

2. Manually create tables (see DATABASE_SCHEMA.sql)

3. Check console for Hibernate errors

## Security Features Implemented

✅ **Password Encryption** - BCrypt hashing
✅ **Data Encryption** - AES encryption for sensitive data (phone numbers)
✅ **Email Confirmation** - Unique token-based verification
✅ **2FA via Email** - Time-limited 6-digit codes
✅ **Session Management** - JWT tokens with expiration
✅ **CORS Protection** - Configured for frontend origin
✅ **SQL Injection Prevention** - JPA/Hibernate parameterized queries
✅ **Input Validation** - Bean validation annotations

## Database Schema

The application automatically creates these tables:

### users
- id (BIGINT, Primary Key)
- first_name (VARCHAR)
- last_name (VARCHAR)
- email (VARCHAR, Unique)
- password (VARCHAR, Encrypted)
- phone_number (VARCHAR, Encrypted)
- email_confirmed (BOOLEAN)
- email_confirmation_token (VARCHAR)
- two_factor_code (VARCHAR)
- two_factor_code_expiry (DATETIME)
- created_at (DATETIME)
- updated_at (DATETIME)

### sessions
- id (BIGINT, Primary Key)
- user_id (BIGINT, Foreign Key → users.id)
- token (VARCHAR, Unique)
- created_at (DATETIME)
- expires_at (DATETIME)
- ip_address (VARCHAR)
- user_agent (VARCHAR)

## Monitoring & Logs

### View Logs in Eclipse

- Check the Console tab for all application logs
- SQL queries are logged (see `spring.jpa.show-sql=true`)

### Enable Debug Logging

Add to `application.properties`:
```properties
logging.level.com.secureauth=DEBUG
logging.level.org.springframework.web=DEBUG
```

## Production Deployment Checklist

Before deploying to production:

- [ ] Change `app.jwt.secret` to a strong, unique key
- [ ] Change `app.encryption.key` to a strong, unique key
- [ ] Update `app.base.url` to your production URL
- [ ] Set `spring.jpa.hibernate.ddl-auto=validate` (not update)
- [ ] Use environment variables for sensitive data
- [ ] Enable HTTPS
- [ ] Configure proper CORS origins
- [ ] Set up database backups
- [ ] Configure proper logging
- [ ] Use a professional email service (not Gmail)
- [ ] Add rate limiting
- [ ] Add input sanitization

## Next Steps

1. ✅ Run the backend successfully
2. ✅ Test all endpoints with Postman
3. ✅ Start the React frontend
4. ✅ Test the complete flow
5. 🎯 Customize as needed
6. 🚀 Deploy to production

## Support & Resources

- Spring Boot Documentation: https://spring.io/projects/spring-boot
- Spring Security: https://spring.io/projects/spring-security
- Hibernate ORM: https://hibernate.org/orm/documentation/
- JWT.io: https://jwt.io/

---

**Congratulations! Your Java Spring Boot backend is ready to use!** 🎉

Start the React frontend and test the complete authentication flow.
