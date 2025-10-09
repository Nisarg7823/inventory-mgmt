# Admin Login Testing Guide

## 🔑 **Correct Admin Credentials**

**Username:** `admin`  
**Password:** `adminPass`

## 🧪 **Test Admin Login**

### **Step 1: Test Login**
```http
POST http://localhost:8080/signin
Content-Type: application/json

{
    "username": "admin",
    "password": "adminPass"
}
```

**Expected Success Response:**
```json
{
    "jwtToken": "eyJhbGciOiJIUzI1NiJ9...",
    "username": "admin",
    "roles": ["ROLE_ADMIN"]
}
```

**If you get an error, try these alternatives:**

### **Alternative 1: Try with "admin" password**
```json
{
    "username": "admin",
    "password": "admin"
}
```

### **Alternative 2: Create admin manually**
If neither works, create admin user:
```http
POST http://localhost:8080/api/user/register
Content-Type: application/json

{
    "username": "newadmin",
    "password": "admin123"
}
```

## 🔍 **Debugging Steps**

### **1. Check if application is running:**
```http
GET http://localhost:8080/test
```

### **2. Check database connection:**
Look for these lines in your application logs:
```
User initialization completed successfully!
```

### **3. Test user creation:**
```http
POST http://localhost:8080/api/user/register
Content-Type: application/json

{
    "username": "testuser",
    "password": "test123"
}
```

## **Most Likely Solution**

**Try these credentials:**
1. **Username:** `admin` **Password:** `adminPass`
2. **Username:** `admin` **Password:** `admin`

**If both fail:**
1. Make sure your database is set up (run `setup-database.bat`)
2. Restart your Spring Boot application
3. Check application logs for user creation messages

## **Quick Test Commands**

### **Curl Command:**
```bash
curl -X POST http://localhost:8080/signin \
  -H "Content-Type: application/json" \
  -d '{"username": "admin", "password": "adminPass"}'
```

### **PowerShell Command:**
```powershell
Invoke-RestMethod -Uri "http://localhost:8080/signin" -Method POST -Headers @{"Content-Type"="application/json"} -Body '{"username": "admin", "password": "adminPass"}'
```

## **Next Steps After Login**

Once you get the JWT token, test admin access:
```http
GET http://localhost:8080/api/user/profile
Authorization: Bearer YOUR_JWT_TOKEN_HERE
```

Create new users as admin:
```http
POST http://localhost:8080/api/admin/users
Authorization: Bearer YOUR_JWT_TOKEN_HERE
Content-Type: application/json

{
    "username": "newuser",
    "password": "pass123",
    "role": "USER"
}
```










