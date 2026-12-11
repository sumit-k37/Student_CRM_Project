#!/bin/bash

# StudentCRM - Quick Start Script for Linux/Mac
# This script starts the backend and opens the debug tool

echo ""
echo "============================================"
echo "  StudentCRM - Quick Start (Linux/Mac)"
echo "============================================"
echo ""

# Check if Java is installed
if ! command -v java &> /dev/null; then
    echo "[ERROR] Java is not installed"
    echo "Please install Java 11+ using:"
    echo "  - macOS: brew install openjdk@11"
    echo "  - Ubuntu: sudo apt-get install openjdk-11-jdk"
    exit 1
fi

echo "[OK] Java is installed"
java -version
echo ""

# Navigate to backend directory
cd backend-java

if [ ! -f "target/student-crm-backend-0.0.1-SNAPSHOT.jar" ]; then
    echo "[ERROR] Backend JAR not found"
    echo "Building backend..."
    mvn clean package -DskipTests
    if [ $? -ne 0 ]; then
        echo "[ERROR] Build failed"
        exit 1
    fi
fi

echo ""
echo "[INFO] Starting StudentCRM Backend..."
echo "[INFO] Port: 8080"
echo "[INFO] Database: localhost:3306/studentcrm"
echo ""

# Start backend
java -jar target/student-crm-backend-0.0.1-SNAPSHOT.jar &
BACKEND_PID=$!

echo ""
echo "[OK] Backend started (PID: $BACKEND_PID)"
echo ""
echo "Waiting for backend to start..."
sleep 5

echo ""
echo "Opening Debug Tool in browser..."

# Open debug tool (works on macOS and Linux with xdg-open)
if command -v open &> /dev/null; then
    open http://localhost:5500/frontend-html/debug-api.html
elif command -v xdg-open &> /dev/null; then
    xdg-open http://localhost:5500/frontend-html/debug-api.html
else
    echo "Please open manually: http://localhost:5500/frontend-html/debug-api.html"
fi

echo ""
echo "============================================"
echo "  Quick Checks:"
echo "============================================"
echo "[1] Backend Console: Should show 'Started StudentCrmApplication'"
echo "[2] Debug Tool: Should show green 'Backend is running'"
echo "[3] Open Frontend: http://localhost:5500/index.html"
echo ""
echo "Tip: Press F12 in browser to open DevTools and watch console logs"
echo ""
echo "To stop backend: kill $BACKEND_PID"
echo ""

# Keep script running
wait $BACKEND_PID
