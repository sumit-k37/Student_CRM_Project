@echo off
REM StudentCRM - Quick Start Script for Windows
REM This script starts the backend and opens the debug tool

echo.
echo ============================================
echo  StudentCRM - Quick Start (Windows)
echo ============================================
echo.

REM Check if Java is installed
java -version >nul 2>&1
if %ERRORLEVEL% neq 0 (
    echo [ERROR] Java is not installed or not in PATH
    echo Please install Java 11+ and add it to your PATH
    pause
    exit /b 1
)

echo [OK] Java is installed
echo.

REM Navigate to backend directory
cd backend-java
if not exist "target\student-crm-backend-0.0.1-SNAPSHOT.jar" (
    echo [ERROR] Backend JAR not found
    echo Building backend...
    call mvn clean package -DskipTests
    if %ERRORLEVEL% neq 0 (
        echo [ERROR] Build failed
        pause
        exit /b 1
    )
)

echo.
echo [INFO] Starting StudentCRM Backend...
echo [INFO] Port: 8080
echo [INFO] Database: localhost:3306/studentcrm
echo.
echo Waiting for backend to start...
timeout /t 3 /nobreak

REM Start backend in new window
start "StudentCRM Backend" java -jar target\student-crm-backend-0.0.1-SNAPSHOT.jar

echo.
echo [OK] Backend started in new window
echo.
echo Opening Debug Tool in 5 seconds...
timeout /t 5 /nobreak

REM Open debug tool
start http://localhost:5500/frontend-html/debug-api.html

echo.
echo ============================================
echo  Quick Checks:
echo ============================================
echo [1] Backend Console: Should show "Started StudentCrmApplication"
echo [2] Debug Tool: Should show green "Backend is running"
echo [3] Open Frontend: http://localhost:5500/index.html
echo.
echo Tip: Press F12 in browser to open DevTools and watch console logs
echo.
pause
