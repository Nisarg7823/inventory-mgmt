#!/bin/bash

echo "Setting up MySQL database for Inventory Management System..."
echo

# Change these credentials according to your MySQL setup
MYSQL_USER="root"
MYSQL_PASSWORD="admin"
MYSQL_HOST="localhost"
MYSQL_PORT="3306"

echo "Connecting to MySQL and creating database..."
mysql -h"$MYSQL_HOST" -P"$MYSQL_PORT" -u"$MYSQL_USER" -p"$MYSQL_PASSWORD" < setup-spring-security-db.sql

if [ $? -eq 0 ]; then
    echo
    echo "✅ Database setup completed successfully!"
    echo
    echo "Database: inventory-mgmt"
    echo "Tables created:"
    echo "  - users"
    echo "  - products"
    echo "  - orders"
    echo "  - order_items"
    echo "  - payments"
    echo "  - audit_logs"
    echo
    echo "Admin user will be created on first application startup:"
    echo "  Username: admin"
    echo "  Password: adminPass"
    echo
else
    echo
    echo "❌ Database setup failed!"
    echo "Please check your MySQL connection and credentials."
    echo
fi
