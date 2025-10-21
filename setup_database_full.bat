@echo off
echo ============================================
echo Splitwise App - Database Setup
echo ============================================
echo.

REM Check if MySQL is running
echo [1/3] Checking MySQL server...
mysql --version >nul 2>&1
if %errorlevel% neq 0 (
    echo ERROR: MySQL is not installed or not in PATH
    echo Please install MySQL and add it to your system PATH
    pause
    exit /b 1
)
echo     ✓ MySQL found

echo.
echo [2/3] Creating database and tables...
echo     This will DROP existing splitwise_app database if it exists!
echo.
set /p confirm="Continue? (y/n): "
if /i not "%confirm%"=="y" (
    echo Setup cancelled.
    pause
    exit /b 0
)

REM Run schema
echo     Running schema.sql...
mysql -u root -p < sql\schema.sql
if %errorlevel% neq 0 (
    echo     ERROR: Failed to create database schema
    pause
    exit /b 1
)
echo     ✓ Database and tables created

echo.
echo [3/3] Loading sample data...
mysql -u root -p < sql\sample_data.sql
if %errorlevel% neq 0 (
    echo     ERROR: Failed to load sample data
    pause
    exit /b 1
)
echo     ✓ Sample data loaded

echo.
echo ============================================
echo Database Setup Complete!
echo ============================================
echo.
echo Sample Users (password: password123):
echo  - hitesh@email.com (Your account)
echo  - priya@email.com
echo  - rahul@email.com
echo  - anjali@email.com
echo  - vikram@email.com
echo  - neha@email.com
echo  - arjun@email.com
echo.
echo You can now run the application:
echo    run.bat
echo.
pause
