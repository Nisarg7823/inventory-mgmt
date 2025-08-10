@echo off
echo Setting up MySQL database for Inventory Management System...
echo.

REM Change these credentials according to your MySQL setup
set MYSQL_USER=root
set MYSQL_PASSWORD=admin
set MYSQL_HOST=localhost
set MYSQL_PORT=3306

echo Connecting to MySQL and creating database...
mysql -h%MYSQL_HOST% -P%MYSQL_PORT% -u%MYSQL_USER% -p%MYSQL_PASSWORD% < setup-spring-security-db.sql

if %ERRORLEVEL% EQU 0 (
    echo.
    echo ✅ Database setup completed successfully!
    echo.
    echo Database: inventory-mgmt
    echo Tables created:
    echo   - users
    echo   - products  
    echo   - orders
    echo   - order_items
    echo   - payments
    echo   - audit_logs
    echo.
    echo Admin user will be created on first application startup:
    echo   Username: admin
    echo   Password: adminPass
    echo.
) else (
    echo.
    echo ❌ Database setup failed!
    echo Please check your MySQL connection and credentials.
    echo.
)

pause
