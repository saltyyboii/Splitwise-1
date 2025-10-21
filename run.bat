@echo off
REM Splitwise Application - Windows Run Script
REM ==========================================

echo.
echo ========================================
echo    Splitwise - Expense Sharing App
echo ========================================
echo.

REM Check if bin directory exists
if not exist "bin" (
    echo Creating bin directory...
    mkdir bin
)

REM Check if MySQL connector exists
if not exist "lib\mysql-connector-j-8.0.33.jar" (
    echo ERROR: MySQL connector not found!
    echo Please ensure lib\mysql-connector-j-8.0.33.jar exists
    pause
    exit /b 1
)

REM Compile Java files
echo Compiling Java source files...
echo.

javac -cp "lib\mysql-connector-j-8.0.33.jar" -d bin src\Main.java src\model\*.java src\controller\*.java src\view\*.java src\view\components\*.java src\util\*.java

if %ERRORLEVEL% NEQ 0 (
    echo.
    echo ERROR: Compilation failed!
    echo Please check for syntax errors in the source code.
    pause
    exit /b 1
)

echo.
echo Compilation successful!
echo.

REM Run the application
echo Starting Splitwise application...
echo.

java -cp "bin;lib\mysql-connector-j-8.0.33.jar" Main

if %ERRORLEVEL% NEQ 0 (
    echo.
    echo ERROR: Application failed to start!
    echo Please check:
    echo   1. MySQL server is running
    echo   2. Database splitwise_app exists
    echo   3. Database credentials in DatabaseConnection.java are correct
    pause
    exit /b 1
)

pause
