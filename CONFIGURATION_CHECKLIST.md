# Configuration Checklist

## Before Running the Application

### ✅ Step 1: MySQL Configuration

- [ ] MySQL Server is installed and running
- [ ] Database `secure_auth_db` is created
- [ ] Root password is set and remembered
- [ ] Port 3306 is accessible

### ✅ Step 2: Update application.properties

Open `src/main/resources/application.properties` and update:

#### Database Configuration
```properties
spring.datasource.password=YOUR_MYSQL_ROOT_PASSWORD
```
Replace `YOUR_MYSQL_ROOT_PASSWORD` with your actual MySQL root password.

#### Email Configuration
```properties
spring.mail.username=your.email@gmail.com
spring.mail.password=YOUR_16_CHAR_APP_PASSWORD
```

**To get Gmail App Password:**
1. Go to https://myaccount.google.com/security
2. Enable 2-Step Verification
3. Go to https://myaccount.google.com/apppasswords
4. Generate app password for "Mail"
5. Copy the 16-character password

#### Other Settings (Optional)
```properties
app.email.from=noreply@secureauth.com    # Can customize
app.base.url=http://localhost:3000       # Frontend URL
```

### ✅ Step 3: Verify Java & Maven

Check versions:
```bash
java -version    # Should be 17 or higher
mvn -version     # Should be 3.6 or higher
```

### ✅ Step 4: Build Project

In Eclipse:
- Right-click project → Maven → Update Project
- Right-click project → Run As → Maven build
- Goals: `clean install`

Or in terminal:
```bash
mvn clean install
```

### ✅ Step 5: Run Application

In Eclipse:
- Right-click `SecureAuthApplication.java`
- Run As → Java Application

Or in terminal:
```bash
mvn spring-boot:run
```

### ✅ Step 6: Verify Application Started

Look for this in console:
```
Started SecureAuthApplication in X.XXX seconds
```

Application should be running on: http://localhost:8080

---

## Quick Configuration Reference

### Minimum Required Changes

**File:** `src/main/resources/application.properties`

```properties
# Line 4 - Change this
spring.datasource.password=YOUR_MYSQL_PASSWORD_HERE

# Line 14 - Change this
spring.mail.username=YOUR_EMAIL@gmail.com

# Line 15 - Change this
spring.mail.password=YOUR_GMAIL_APP_PASSWORD_HERE
```

That's it! These 3 values MUST be changed for the application to work.

---

## Test Configuration

### Test Database Connection

Create a simple test in MySQL Workbench:
```sql
-- Should connect without error
USE secure_auth_db;
SHOW TABLES;
```

### Test Email Configuration

After starting the application, try registering a user.
You should receive a confirmation email.

---

## Troubleshooting Configuration Issues

### MySQL Connection Failed
- Verify MySQL is running
- Check username is `root`
- Check password is correct
- Verify database `secure_auth_db` exists

### Email Not Sending
- Verify Gmail 2-Step Verification is enabled
- Use App Password, not regular password
- Check for "Less secure app" settings
- Try port 587 instead of 465

### Application Won't Start
- Check Java version (must be 17+)
- Verify all Maven dependencies downloaded
- Check console for specific error messages
- Ensure port 8080 is not in use

---

## Production Checklist

Before deploying to production:

- [ ] Change `app.jwt.secret` to unique value
- [ ] Change `app.encryption.key` to unique value
- [ ] Set `spring.jpa.hibernate.ddl-auto=validate`
- [ ] Use environment variables for passwords
- [ ] Enable HTTPS
- [ ] Use production email service
- [ ] Configure proper logging
- [ ] Set up database backups

---

## Need Help?

1. Check `SETUP_GUIDE.md` for detailed instructions
2. Review console logs for error messages
3. Verify all checklist items above
4. Check that frontend is configured to connect to localhost:8080
