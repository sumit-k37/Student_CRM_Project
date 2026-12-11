@echo off
REM Student CRM Setup Script for Windows

echo.
echo ==========================================
echo    Student CRM - Setup Script
echo ==========================================
echo.

REM Check if Java is installed
java -version >nul 2>&1
if %errorlevel% neq 0 (
    echo [x] Java is not installed. Please install JDK 17 or higher
    pause
    exit /b 1
)

for /f "tokens=*" %%i in ('java -version 2^>^&1 ^| findstr "version"') do set JAVA_VERSION=%%i
echo [OK] Java is installed: %JAVA_VERSION%

REM Check if Maven is installed
mvn -version >nul 2>&1
if %errorlevel% neq 0 (
    echo [x] Maven is not installed. Please install Maven 3.6 or higher
    pause
    exit /b 1
)

for /f "tokens=*" %%i in ('mvn -version ^| findstr "Apache Maven"') do set MAVEN_VERSION=%%i
echo [OK] Maven is installed: %MAVEN_VERSION%

REM Backend Setup
echo.
echo Setting up Backend...
cd backend-java

if not exist "target" (
    echo Building backend with Maven...
    call mvn clean compile
)

echo Backend setup complete!

cd ..

REM Frontend Setup
echo.
echo Setting up Frontend...
cd frontend-html

echo Frontend setup complete!

cd ..

echo.
echo ==========================================
echo    Setup Completed!
echo ==========================================
echo.
echo Next steps:
echo 1. Create MySQL database: CREATE DATABASE student_crm;
echo 2. Update backend-java\src\main\resources\application.properties with your MySQL credentials
echo 3. Start backend: cd backend-java ^&^& mvn spring-boot:run
echo 4. Open frontend-html\index.html in your browser
echo.
echo Default login (after creating admin account):
echo Username: admin
echo Password: admin123
echo.
pause
