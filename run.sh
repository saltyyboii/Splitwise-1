#!/bin/bash
# Splitwise Application - Unix/Mac Run Script
# ==========================================

echo ""
echo "========================================"
echo "   Splitwise - Expense Sharing App"
echo "========================================"
echo ""

# Check if bin directory exists
if [ ! -d "bin" ]; then
    echo "Creating bin directory..."
    mkdir -p bin
fi

# Check if MySQL connector exists
if [ ! -f "lib/mysql-connector-j-8.0.33.jar" ]; then
    echo "ERROR: MySQL connector not found!"
    echo "Please ensure lib/mysql-connector-j-8.0.33.jar exists"
    exit 1
fi

# Compile Java files
echo "Compiling Java source files..."
echo ""

find src -name "*.java" -print | xargs javac -cp "lib/mysql-connector-j-8.0.33.jar" -d bin

if [ $? -ne 0 ]; then
    echo ""
    echo "ERROR: Compilation failed!"
    echo "Please check for syntax errors in the source code."
    exit 1
fi

echo ""
echo "Compilation successful!"
echo ""

# Run the application
echo "Starting Splitwise application..."
echo ""

java -cp "bin:lib/mysql-connector-j-8.0.33.jar" Main

if [ $? -ne 0 ]; then
    echo ""
    echo "ERROR: Application failed to start!"
    echo "Please check:"
    echo "  1. MySQL server is running"
    echo "  2. Database splitwise_app exists"
    echo "  3. Database credentials in DatabaseConnection.java are correct"
    exit 1
fi
