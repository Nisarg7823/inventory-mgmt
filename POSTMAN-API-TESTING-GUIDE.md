# Postman API Testing Guide

## Why You Were Getting "Unauthorized" Error

Your Spring Boot application uses **JWT (JSON Web Token) authentication**, which means:

1. **All endpoints except `/signin` and `/test` require authentication**
2. **You need to login first to get a JWT token**
3. **You must include this JWT token in subsequent API requests**

## Step-by-Step Testing Guide

### 🔧 **Setup**

Make sure your application is running on `http://localhost:8080` (or your configured port).

### 📝 **Step 1: Test Public Endpoint (No Auth Required)**

**Request:**
```http
GET http://localhost:8080/test
```

**Expected Response:**
```json
{
    "message": "Public endpoint - no authentication required",
    "timestamp": "2024-01-15T10:30:45.123"
}
```

---

### 🔐 **Step 2: Login to Get JWT Token**

**Request:**
```http
POST http://localhost:8080/signin
Content-Type: application/json

{
    "username": "admin",
    "password": "adminPass"
}
```

**Expected Response:**
```json
{
    "jwtToken": "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJhZG1pbiIsImlhdCI6MTY0...",
    "username": "admin",
    "roles": ["ROLE_ADMIN"]
}
```

**⚠️ IMPORTANT:** Copy the `jwtToken` value - you'll need it for protected endpoints!

---

### 🔒 **Step 3: Access Protected Endpoints**

For any protected endpoint, you need to include the JWT token in the **Authorization header**.

#### **Test Protected Endpoint:**

**Request:**
```http
GET http://localhost:8080/api/test-protected
Authorization: Bearer eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJhZG1pbiIsImlhdCI6MTY0...
```

**In Postman:**
1. Go to **Headers** tab
2. Add header: `Authorization`
3. Value: `Bearer YOUR_JWT_TOKEN_HERE`

**Expected Response:**
```json
{
    "message": "Protected endpoint - authentication required",
    "timestamp": "2024-01-15T10:30:45.123"
}
```

#### **Get All Users:**

**Request:**
```http
GET http://localhost:8080/api/users
Authorization: Bearer YOUR_JWT_TOKEN_HERE
```

---

## 🎯 **Common Postman Configuration**

### Method 1: Manual Headers
For each request, add to **Headers** tab:
- **Key:** `Authorization`
- **Value:** `Bearer YOUR_JWT_TOKEN_HERE`

### Method 2: Environment Variables (Recommended)
1. Create a Postman Environment
2. Add variable: `jwt_token`
3. After login, set the token value
4. Use `{{jwt_token}}` in headers

**Authorization Header Value:** `Bearer {{jwt_token}}`

---

## 📊 **Available Endpoints**

### **Public Endpoints (No Auth Required):**
- `GET /test` - Test endpoint
- `POST /signin` - Login endpoint

### **Protected Endpoints (JWT Required):**
- `GET /api/users` - Get all users
- `GET /api/users/{id}` - Get user by ID
- `POST /api/users` - Create new user
- `PUT /api/users/{id}` - Update user
- `DELETE /api/users/{id}` - Delete user
- `GET /api/test-protected` - Test protected endpoint

---

## 🚨 **Troubleshooting Common Issues**

### 1. **"Unauthorized" Error**
**Cause:** Missing or invalid JWT token
**Solution:** 
- Login first with `/signin`
- Copy the JWT token
- Add `Authorization: Bearer YOUR_TOKEN` header

### 2. **"Invalid credentials" Error**
**Cause:** Wrong username/password
**Solution:** Use default credentials:
- Username: `admin`
- Password: `adminPass`

### 3. **"Token expired" Error**
**Cause:** JWT token expired (24 hours)
**Solution:** Login again to get a new token

### 4. **"Bad Request" Error**
**Cause:** Missing or malformed request body
**Solution:** Check JSON format and required fields

---

## 📋 **Postman Collection Examples**

### Login Request
```json
{
    "name": "Login",
    "request": {
        "method": "POST",
        "header": [
            {
                "key": "Content-Type",
                "value": "application/json"
            }
        ],
        "body": {
            "mode": "raw",
            "raw": "{\n    \"username\": \"admin\",\n    \"password\": \"adminPass\"\n}"
        },
        "url": {
            "raw": "http://localhost:8080/signin",
            "protocol": "http",
            "host": ["localhost"],
            "port": "8080",
            "path": ["signin"]
        }
    }
}
```

### Protected Request
```json
{
    "name": "Get Users",
    "request": {
        "method": "GET",
        "header": [
            {
                "key": "Authorization",
                "value": "Bearer {{jwt_token}}"
            }
        ],
        "url": {
            "raw": "http://localhost:8080/api/users",
            "protocol": "http",
            "host": ["localhost"],
            "port": "8080",
            "path": ["api", "users"]
        }
    }
}
```

---

## 🔄 **Quick Test Workflow**

1. **Test public endpoint:** `GET /test`
2. **Login:** `POST /signin` with admin credentials
3. **Copy JWT token** from response
4. **Test protected endpoint:** `GET /api/test-protected` with JWT
5. **Access your APIs:** Use JWT token for all protected endpoints

**Remember:** Include `Bearer ` (with space) before the token in the Authorization header!

