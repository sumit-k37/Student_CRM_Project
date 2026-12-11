# Student CRM System - Java Backend + HTML Frontend

A complete Student Customer Relationship Management (CRM) system built with Java Spring Boot backend and pure HTML/CSS/JavaScript frontend.

## 🏗️ Architecture

### Backend (Java Spring Boot)
- **Framework**: Spring Boot 3.1.0
- **Database**: MySQL 8.0
- **Security**: JWT Authentication
- **ORM**: JPA/Hibernate
- **Build Tool**: Maven

### Frontend (HTML/CSS/JS)
- **Vanilla JavaScript**: ES6+ features
- **CSS**: Modern responsive design
- **No frameworks**: Pure HTML, CSS, JavaScript

## 📋 Prerequisites

- **Java**: JDK 17 or higher
- **Maven**: 3.6+ (for building Java backend)
- **MySQL**: 8.0 or higher
- **Web Browser**: Modern browser with ES6 support

## 🚀 Quick Start

### 1. Database Setup

Create MySQL database:
```sql
CREATE DATABASE student_crm;
```

Set the database connection with environment variables or update `backend-java/src/main/resources/application.properties`:
```properties
SPRING_DATASOURCE_URL=jdbc:mysql://localhost:3306/student_crm?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
SPRING_DATASOURCE_USERNAME=your_mysql_username
SPRING_DATASOURCE_PASSWORD=your_mysql_password
```

The backend uses JPA/Hibernate, creates the schema automatically, and loads `data.sql` on startup.

### 2. Backend Setup

```bash
cd backend-java
mvn clean install
mvn spring-boot:run
```

Backend will run on: `http://localhost:8080`

### 3. Frontend Setup

Simply open `frontend-html/index.html` in your web browser, or serve it with any web server:

```bash
cd frontend-html
python -m http.server 3000
```

Frontend will be available at: `http://localhost:3000`

## 🔐 First Time Setup

### Create Admin Account

Use Postman or curl to create the first admin account:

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

### Login

1. Open `http://localhost:3000` in your browser
2. Login with:
   - **Username**: admin
   - **Password**: admin123

## 📊 Features

### ✅ Admin Dashboard
- **Login System**: Secure JWT-based authentication
- **Overview Dashboard**: Statistics and metrics
- **User Management**: Add, edit, delete counselors
- **List Management**: Create and manage lead lists by source
- **Lead Management**: Add leads, bulk import, update status
- **Responsive Design**: Works on desktop and mobile

### ✅ Database Schema

#### Admin Table
```sql
CREATE TABLE admins (
    admin_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    phone VARCHAR(20) NOT NULL,
    username VARCHAR(255) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(50) DEFAULT 'admin',
    status ENUM('Active', 'Inactive') DEFAULT 'Active',
    created_date DATETIME DEFAULT CURRENT_TIMESTAMP
);
```

#### Counselor Table
```sql
CREATE TABLE counselors (
    counselor_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    phone VARCHAR(20) NOT NULL,
    username VARCHAR(255) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(50) DEFAULT 'counselor',
    assigned_leads_count INT DEFAULT 0,
    status ENUM('Active', 'Inactive') DEFAULT 'Active',
    joining_date DATETIME DEFAULT CURRENT_TIMESTAMP
);
```

#### Leads Table
```sql
CREATE TABLE leads (
    enquiry_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    student_name VARCHAR(255) NOT NULL,
    phone VARCHAR(20) NOT NULL,
    email VARCHAR(255) NOT NULL,
    college_name VARCHAR(255),
    university VARCHAR(255),
    qualification VARCHAR(255),
    location VARCHAR(255),
    course VARCHAR(255),
    source ENUM('Meta', 'Website', 'Google', 'Instagram'),
    status ENUM('New', 'Called', 'Follow_up', 'Closed', 'Converted') DEFAULT 'New',
    stage ENUM('Open', 'CNR', 'Call_Back', 'Stage_2', 'Stage_2_5', 'Admission_done') DEFAULT 'Open',
    assigned_counselor_id BIGINT,
    created_date DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_date DATETIME,
    FOREIGN KEY (assigned_counselor_id) REFERENCES counselors(counselor_id)
);
```

#### Leads Lists Table
```sql
CREATE TABLE leads_lists (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(255) NOT NULL,
    source ENUM('Meta', 'Website', 'Google', 'Instagram') NOT NULL,
    total_leads INT DEFAULT 0,
    description TEXT,
    created_date DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_date DATETIME
);
```

## 🔗 API Endpoints

### Authentication
```
POST   /api/auth/login      - Admin login
POST   /api/auth/register   - Admin registration
```

### Users Management
```
GET    /api/users                    - Get all users
POST   /api/users/counselor          - Add counselor
PUT    /api/users/{userId}           - Update user
DELETE /api/users/{userId}           - Delete user
```

### Leads Management
```
GET    /api/leads                    - Get all leads
POST   /api/leads                    - Add lead
POST   /api/leads/import             - Import leads (CSV)
PUT    /api/leads/{leadId}           - Update lead
POST   /api/leads/assign             - Assign lead to counselor
DELETE /api/leads/{leadId}           - Delete lead
```

### Lists Management
```
GET    /api/lists                    - Get all lists
POST   /api/lists                    - Create list
PUT    /api/lists/{listId}           - Update list
DELETE /api/lists/{listId}           - Delete list
```

### Dashboard
```
GET    /api/dashboard/stats          - Get dashboard statistics
```

## 🎨 Frontend Structure

```
frontend-html/
├── index.html              # Main HTML file
├── css/
│   ├── styles.css         # Base styles and utilities
│   ├── auth.css           # Login page styles
│   ├── dashboard.css      # Dashboard layout styles
│   └── modal.css          # Modal dialog styles
└── js/
    ├── api.js             # API configuration and utilities
    ├── auth.js            # Authentication module
    ├── dashboard.js       # Dashboard management
    ├── users.js           # User management module
    ├── lists.js           # List management module
    ├── leads.js           # Lead management module
    └── app.js             # Application initialization
```

## 🔧 Development

### Backend Development
```bash
cd backend-java
mvn spring-boot:run          # Run with hot reload
mvn clean compile           # Compile only
mvn test                    # Run tests
```

### Frontend Development
Since it's pure HTML/CSS/JS, you can:
- Open `index.html` directly in browser
- Use a local web server for better development experience
- Make changes and refresh browser

### Database Migrations
Spring Boot auto-creates tables based on JPA entities. To modify schema:
1. Update entity classes
2. Restart application (tables will be updated automatically)

## 🔒 Security Features

- **JWT Authentication**: Secure token-based authentication
- **Password Encryption**: BCrypt password hashing
- **CORS Configuration**: Cross-origin resource sharing setup
- **Role-based Access**: Admin-only endpoints protection
- **SQL Injection Prevention**: JPA parameterized queries

## 📱 Responsive Design

The frontend is fully responsive and works on:
- **Desktop**: Full feature set
- **Tablet**: Optimized layout
- **Mobile**: Touch-friendly interface

## 🐛 Troubleshooting

### Backend Issues
- **Port 8080 occupied**: Change `server.port` in `application.properties`
- **Database connection failed**: Check MySQL credentials and database name
- **JWT errors**: Verify `jwt.secret` in `application.properties`

### Frontend Issues
- **CORS errors**: Ensure backend is running and CORS is configured
- **API calls failing**: Check network tab in browser dev tools
- **JavaScript errors**: Check browser console for errors

### Common Solutions
```bash
# Clear Maven cache
mvn clean

# Check MySQL connection
mysql -u username -p database_name

# Check if port is available
netstat -ano | findstr :8080
```

## 🚀 Deployment

### Backend Deployment
```bash
cd backend-java
mvn clean package
java -jar target/student-crm-backend-0.0.1-SNAPSHOT.jar
```

### Frontend Deployment
Deploy static files to any web server (Apache, Nginx, etc.)

## 📈 Future Enhancements

- [ ] Counselor role dashboard
- [ ] Performance reports and analytics
- [ ] Calendar integration for follow-ups
- [ ] SMS/Email notifications
- [ ] Call recording integration
- [ ] Advanced filtering and search
- [ ] Data export functionality
- [ ] Real-time notifications
- [ ] Multi-language support

## 📞 Support

For issues:
1. Check application logs
2. Verify database connections
3. Test API endpoints with Postman
4. Check browser developer tools

## 📄 License

MIT License - See LICENSE file for details

---

**Happy coding! 🎉**
