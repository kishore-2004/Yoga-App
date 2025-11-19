@echo off
echo Testing Backend Configuration...
echo.

echo 1. Checking Java version...
java -version
if %errorlevel% neq 0 (
    echo ERROR: Java not found! Please install Java 17+
    pause
    exit /b 1
)

echo.
echo 2. Checking Maven...
mvn -version
if %errorlevel% neq 0 (
    echo ERROR: Maven not found! Please install Maven
    pause
    exit /b 1
)

echo.
echo 3. Checking MySQL connection...
mysql -u root -pRoot@2025 -e "SELECT 1;" 2>nul
if %errorlevel% neq 0 (
    echo ERROR: Cannot connect to MySQL! Check if MySQL is running and password is correct
    pause
    exit /b 1
)

echo.
echo 4. Creating database if not exists...
mysql -u root -pRoot@2025 -e "CREATE DATABASE IF NOT EXISTS yoga_attendance;"

echo.
echo 5. All checks passed! Starting backend...
mvn spring-boot:run