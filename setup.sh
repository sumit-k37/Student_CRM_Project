#!/bin/bash

# Student CRM Setup Script for Linux/Mac
echo "=========================================="
echo "   Student CRM - Setup Script"
echo "=========================================="
echo ""

# Check if Java is installed
if ! command -v java &> /dev/null; then
    echo "❌ Java is not installed. Please install JDK 17+"
    exit 1
fi

echo "✅ Java is installed: $(java -version 2>&1 | head -n 1)"

# Check if Maven is installed
if ! command -v mvn &> /dev/null; then
    echo "❌ Maven is not installed. Please install Maven 3.6+"
    exit 1
fi

echo "✅ Maven is installed: $(mvn -version | head -n 1)"

# Backend Setup
echo ""
echo "Setting up Backend..."
cd backend-java

if [ ! -d "target" ]; then
    echo "Building backend with Maven..."
    mvn clean compile
fi

echo "Backend setup complete!"

cd ..

# Frontend Setup
echo ""
echo "Setting up Frontend..."
cd frontend-html

echo "Frontend setup complete!"

cd ..

echo ""
echo "=========================================="
echo "   Setup Completed!"
echo "=========================================="
echo ""
echo "Next steps:"
echo "1. Create MySQL database: CREATE DATABASE student_crm;"
echo "2. Update backend-java/src/main/resources/application.properties with your MySQL credentials"
echo "3. Start backend: cd backend-java && mvn spring-boot:run"
echo "4. Open frontend-html/index.html in your browser"
echo ""
echo "Default login (after creating admin account):"
echo "Username: admin"
echo "Password: admin123"
echo ""
