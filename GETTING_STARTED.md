# Student CRM - Getting Started Guide

## Prerequisites

Before you start, make sure you have:
- **Java JDK**: 17 or higher - [Download](https://adoptium.net/)
- **Maven**: 3.6+ - [Download](https://maven.apache.org/download.cgi)
- **MySQL**: 8.0 or higher - [Download](https://dev.mysql.com/downloads/mysql/)
- **Web Browser**: Modern browser with JavaScript enabled

## Quick Start (4 Steps)

### Step 1: Install Dependencies

**Windows Users:**
```bash
setup.bat
```

**Mac/Linux Users:**
```bash
bash setup.sh
```

**Manual Setup:**
```bash
# Backend
cd backend-java
mvn clean compile

# Frontend - No setup needed (pure HTML/CSS/JS)
```

### Step 2: Database Setup

1. **Install MySQL** and start the MySQL service
2. **Create database:**
   ```sql
   CREATE DATABASE student_crm;
   ```
3. **Update database credentials** in `backend-java/src/main/resources/application.properties`:
   ```properties
   spring.datasource.username=your_mysql_username
   spring.datasource.password=your_mysql_password
   ```

### Step 3: Start the Application

**Terminal 1 - Backend Server:**
```bash
cd backend-java
mvn spring-boot:run
```

You should see:
```
Tomcat started on port(s): 8080 (http)
Started StudentCrmApplication
```

**Terminal 2 - Frontend:**
Simply open `frontend-html/index.html` in your web browser, or serve it:

```bash
cd frontend-html
python -m http.server 3000
```

### Step 4: Create Admin Account & Login

**Create Admin Account:**
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Admin User",
    "email": "admin@example.com",
    "phone": "9876543210",
    "username": "admin",
    "password": "admin123"
  }'
```

**Login:**
1. Open `http://localhost:3000` in browser
2. Enter credentials:
   - **Username**: admin
   - **Password**: admin123

## Project Structure

```
StudentCRM/
├── backend-java/                    # Spring Boot backend
│   ├── src/main/java/com/studentcrm/
│   │   ├── StudentCrmApplication.java
│   │   ├── controller/              # REST controllers
│   │   ├── model/                   # JPA entities
│   │   ├── repository/              # JPA repositories
│   │   ├── service/                 # Business logic
│   │   └── config/                  # Configuration classes
│   ├── src/main/resources/
│   │   └── application.properties   # Database & app config
│   └── pom.xml                      # Maven dependencies
│
└── frontend-html/                   # Pure HTML/CSS/JS frontend
    ├── index.html                   # Main HTML file
    ├── css/                         # Stylesheets
    │   ├── styles.css              # Base styles
    │   ├── auth.css                # Login styles
    │   ├── dashboard.css           # Dashboard styles
    │   └── modal.css               # Modal styles
    └── js/                         # JavaScript modules
        ├── api.js                  # API utilities
        ├── auth.js                 # Authentication
        ├── dashboard.js            # Dashboard logic
        ├── users.js                # User management
        ├── lists.js                # List management
        ├── leads.js                # Lead management
        └── app.js                  # App initialization
```

## Features Overview

### Admin Dashboard
- **Secure Login**: JWT-based authentication
- **Overview**: Dashboard with statistics
- **User Management**: Add/edit/delete counselors
- **List Management**: Create/manage lead lists by source
- **Lead Management**: Add leads, bulk import, assign to counselors
- **Responsive**: Works on all devices

### Database Tables
1. **admins** - System administrators
2. **counselors** - User counselors
3. **leads** - Student enquiries
4. **leads_lists** - Organized lead lists

## API Endpoints

### Authentication
```
POST /api/auth/login     - Login
POST /api/auth/register  - Register admin
```

### Users
```
GET  /api/users              - Get all users
POST /api/users/counselor    - Add counselor
PUT  /api/users/{id}         - Update user
DEL  /api/users/{id}         - Delete user
```

### Leads
```
GET  /api/leads              - Get all leads
POST /api/leads              - Add lead
POST /api/leads/import       - Import CSV
PUT  /api/leads/{id}         - Update lead
POST /api/leads/assign       - Assign to counselor
DEL  /api/leads/{id}         - Delete lead
```

### Lists
```
GET  /api/lists              - Get all lists
POST /api/lists              - Create list
PUT  /api/lists/{id}         - Update list
DEL  /api/lists/{id}         - Delete list
```

## Common Issues & Solutions

### Backend Issues

**"Failed to determine a suitable driver class"**
- Check MySQL connector dependency in pom.xml
- Ensure MySQL service is running

**"Access denied for user"**
- Verify MySQL username/password in application.properties
- Grant proper permissions: `GRANT ALL ON student_crm.* TO 'user'@'localhost';`

**Port 8080 already in use**
- Change port in application.properties: `server.port=8081`

### Frontend Issues

**CORS errors**
- Backend must be running for API calls to work
- Check browser network tab for failed requests

**JavaScript errors**
- Open browser developer tools (F12)
- Check console for JavaScript errors
- Ensure all JS files are loaded

**Login not working**
- Verify backend is running on port 8080
- Check browser network tab for API calls
- Ensure admin account was created successfully

### Database Issues

**"Unknown database 'student_crm'"**
```sql
CREATE DATABASE student_crm;
```

**Tables not created**
- Spring Boot auto-creates tables
- Check application.properties for correct JPA settings
- Restart backend application

## Development Tips

### Backend Development
- Use `mvn spring-boot:run` for development (hot reload)
- Check `http://localhost:8080/api/health` for status
- View H2 console at `http://localhost:8080/h2-console` (if using H2)

### Frontend Development
- Open `index.html` directly in browser
- Use browser developer tools for debugging
- All changes are reflected immediately on refresh

### API Testing
Use Postman or curl:
```bash
# Test login
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}'
```

## Security Notes

- **Passwords**: Hashed with BCrypt
- **JWT Tokens**: Secure authentication
- **CORS**: Configured for local development
- **SQL Injection**: Prevented by JPA

## Performance Tips

- **Database Indexes**: Add indexes on frequently queried columns
- **Connection Pooling**: Configured automatically by Spring
- **Caching**: Consider Redis for session caching
- **Pagination**: Implement for large datasets

## Deployment

### Backend Deployment
```bash
cd backend-java
mvn clean package
java -jar target/student-crm-backend-0.0.1-SNAPSHOT.jar
```

### Frontend Deployment
Deploy static files to any web server:
- Apache HTTP Server
- Nginx
- AWS S3 + CloudFront
- Vercel, Netlify, etc.

## Next Steps

1. **Add Counselor Dashboard** - Separate interface for counselors
2. **Email/SMS Integration** - Notifications for leads
3. **Reports & Analytics** - Performance metrics
4. **Calendar Integration** - Follow-up scheduling
5. **File Upload** - Document management
6. **Multi-tenancy** - Multiple organizations

## Support

- Check application logs in terminal
- Use browser developer tools
- Test API endpoints with Postman
- Verify database connections

---

**Happy coding! 🚀**
