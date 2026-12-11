@echo off
REM Student CRM - Test Script

echo.
echo ==========================================
echo    Student CRM - Test Script
echo ==========================================
echo.

REM Test 1: Check if Java is available
echo [TEST 1] Checking Java installation...
java -version >nul 2>&1
if %errorlevel% neq 0 (
    echo [FAIL] Java is not installed or not in PATH
    goto :error
) else (
    echo [PASS] Java is available
)

REM Test 2: Check if Maven is available
echo.
echo [TEST 2] Checking Maven installation...
mvn -version >nul 2>&1
if %errorlevel% neq 0 (
    echo [FAIL] Maven is not installed or not in PATH
    goto :error
) else (
    echo [PASS] Maven is available
)

REM Test 3: Check if backend compiles
echo.
echo [TEST 3] Testing backend compilation...
cd backend-java
call mvn clean compile >nul 2>&1
if %errorlevel% neq 0 (
    echo [FAIL] Backend compilation failed
    cd ..
    goto :error
) else (
    echo [PASS] Backend compiles successfully
)
cd ..

REM Test 4: Check if frontend files exist
echo.
echo [TEST 4] Checking frontend files...
if exist "frontend-html\index.html" (
    echo [PASS] Frontend index.html exists
) else (
    echo [FAIL] Frontend index.html not found
    goto :error
)

if exist "frontend-html\css\styles.css" (
    echo [PASS] Frontend CSS exists
) else (
    echo [FAIL] Frontend CSS not found
    goto :error
)

if exist "frontend-html\js\app.js" (
    echo [PASS] Frontend JavaScript exists
) else (
    echo [FAIL] Frontend JavaScript not found
    goto :error
)

REM Test 5: Check database configuration
echo.
echo [TEST 5] Checking database configuration...
if exist "backend-java\src\main\resources\application.properties" (
    echo [PASS] Database configuration file exists
    findstr "spring.datasource" "backend-java\src\main\resources\application.properties" >nul
    if %errorlevel% neq 0 (
        echo [WARN] Database configuration may not be complete
    ) else (
        echo [PASS] Database configuration appears to be set
    )
) else (
    echo [FAIL] Database configuration file not found
    goto :error
)

echo.
echo ==========================================
echo    All Tests Passed!
echo ==========================================
echo.
echo Your Student CRM system is ready to run!
echo.
echo Next steps:
echo 1. Create MySQL database: CREATE DATABASE student_crm;
echo 2. Update database credentials in backend-java\src\main\resources\application.properties
echo 3. Start backend: cd backend-java ^&^& mvn spring-boot:run
echo 4. Open frontend-html\index.html in your browser
echo.
echo Default admin login (after creating account):
echo Username: admin
echo Password: admin123
echo.
goto :end

:error
echo.
echo ==========================================
echo    Test Failed!
echo ==========================================
echo.
echo Please check the error messages above and fix the issues.
echo.

:end
pause
