# Inventory Management System - Complete Flow Documentation

## Table of Contents
1. [System Overview](#system-overview)
2. [Architecture](#architecture)
3. [Database Schema](#database-schema)
4. [Authentication & Authorization Flow](#authentication--authorization-flow)
5. [Core Business Flows](#core-business-flows)
6. [API Endpoints](#api-endpoints)
7. [Flow Diagrams](#flow-diagrams)
8. [Security Implementation](#security-implementation)
9. [Technology Stack](#technology-stack)

## System Overview

The Inventory Management System is a comprehensive Spring Boot application designed to manage inventory, orders, customers, suppliers, and payments. It provides real-time inventory tracking, order processing, and administrative capabilities with role-based access control.

### Key Features
- **User Management**: Role-based authentication (ADMIN/USER)
- **Inventory Management**: Real-time stock tracking with low-stock alerts
- **Order Processing**: Complete order lifecycle management
- **Customer Management**: Customer profiles and order history
- **Supplier Management**: Supplier relationships and performance tracking
- **Payment Processing**: Payment tracking and refund management
- **Audit Logging**: Complete audit trail for all operations
- **Notifications**: System alerts for low stock and other events

## Architecture

### Technology Stack
- **Backend**: Spring Boot 3.4.1
- **Database**: MySQL 8.0
- **Security**: Spring Security with JWT
- **ORM**: Spring Data JPA with Hibernate
- **Build Tool**: Maven
- **Java Version**: 17

### Project Structure
```
src/main/java/com/inventory/order/
├── auth/                    # Authentication & JWT handling
├── config/                  # Security and CORS configuration
├── controller/              # REST API endpoints
├── dto/                     # Data Transfer Objects
├── model/                   # JPA entities
└── repository/              # Data access layer
```

## Database Schema

### Core Entities

#### Users & Authentication
- **Users**: Basic user credentials (username, password, enabled)
- **UserProfile**: Extended user information (email, name, address)

#### Business Entities
- **Product**: Inventory items with SKU, price, stock quantity
- **Order**: Customer orders with status tracking
- **OrderItem**: Individual items within orders
- **Customer**: Customer information and statistics
- **Supplier**: Supplier information and performance metrics
- **Payment**: Payment records and transaction tracking

#### System Entities
- **InventoryMovement**: Stock change history
- **Notification**: System alerts and notifications
- **AuditLog**: Complete audit trail

### Entity Relationships
- Order → OrderItem (One-to-Many)
- Order → Payment (One-to-Many)
- Product → InventoryMovement (One-to-Many)
- Users → UserProfile (One-to-One)

## Authentication & Authorization Flow

### JWT-Based Authentication
1. User submits credentials to `/auth/login`
2. System validates credentials against database
3. JWT token generated with user roles
4. Token returned to client
5. Client includes token in subsequent requests
6. AuthTokenFilter validates token on each request
7. Security context populated with user details

### Role-Based Access Control
- **ADMIN**: Full system access
- **USER**: Limited access to specific endpoints

## Core Business Flows

### 1. Order Processing Flow
1. Customer places order with items
2. System validates stock availability
3. Order created with PENDING status
4. Stock quantities reduced
5. Inventory movements recorded
6. Payment processed
7. Order status updated (PAID → SHIPPED → DELIVERED)

### 2. Inventory Management Flow
1. Products added to inventory
2. Stock levels tracked in real-time
3. Low-stock alerts generated
4. Reorder process triggered
5. Stock adjustments recorded
6. Movement history maintained

### 3. Customer Management Flow
1. Customer registration
2. Profile creation and updates
3. Order history tracking
4. Preference management
5. Performance analytics

## API Endpoints

### Authentication
- `POST /auth/login` - User login
- `GET /auth/test` - Public test endpoint
- `GET /auth/api/test-protected` - Protected test endpoint

### Products
- `GET /api/products` - List all products
- `GET /api/products/{id}` - Get product by ID
- `POST /api/products` - Create product (ADMIN)
- `PUT /api/products/{id}` - Update product (ADMIN)
- `DELETE /api/products/{id}` - Delete product (ADMIN)

### Orders
- `GET /api/orders` - List orders (ADMIN)
- `GET /api/orders/{id}` - Get order details
- `POST /api/orders` - Create new order
- `PUT /api/orders/{id}` - Update order

### Inventory
- `GET /api/inventory` - List inventory with stock levels
- `GET /api/inventory/{productId}` - Get inventory for product
- `GET /api/inventory/low-stock` - Get low-stock items
- `POST /api/inventory/reorder` - Trigger reorder (ADMIN)
- `POST /api/inventory/adjust` - Manual stock adjustment (ADMIN)
- `GET /api/inventory/history` - Stock movement history

### Customers
- `GET /api/customers` - List customers (ADMIN)
- `GET /api/customers/{id}` - Get customer details
- `POST /api/customers` - Create customer (ADMIN)
- `PUT /api/customers/{id}` - Update customer (ADMIN)
- `DELETE /api/customers/{id}` - Delete customer (ADMIN)
- `GET /api/customers/{id}/orders` - Get customer orders
- `GET /api/customers/stats` - Customer statistics

### Suppliers
- `GET /api/suppliers` - List suppliers (ADMIN)
- `GET /api/suppliers/{id}` - Get supplier details
- `POST /api/suppliers` - Create supplier (ADMIN)
- `PUT /api/suppliers/{id}` - Update supplier (ADMIN)
- `DELETE /api/suppliers/{id}` - Delete supplier (ADMIN)
- `GET /api/suppliers/{id}/orders` - Get supplier orders
- `POST /api/suppliers/{id}/rate` - Rate supplier

### Payments
- `GET /api/payments` - List payments (ADMIN)
- `GET /api/payments/{id}` - Get payment details
- `POST /api/payments` - Create payment
- `PUT /api/payments/{id}/status` - Update payment status (ADMIN)
- `POST /api/payments/{id}/refund` - Process refund (ADMIN)
- `GET /api/payments/stats` - Payment statistics (ADMIN)

### Admin
- `GET /api/admin/get-all-users` - List all users (ADMIN)
- `POST /api/admin/add-user` - Create user (ADMIN)
- `DELETE /api/admin/users/{username}` - Delete user (ADMIN)
- `PUT /api/admin/users/{username}/password` - Change password (ADMIN)
- `PUT /api/admin/users/{username}/roles` - Update user role (ADMIN)
- `POST /api/admin/users/bulk` - Bulk create users (ADMIN)

## Flow Diagrams

### System Architecture Diagram

```mermaid
graph TB
    Client[Client Application] --> Gateway[API Gateway]
    Gateway --> Auth[Authentication Service]
    Gateway --> Controller[Controller Layer]
    
    Controller --> Service[Service Layer]
    Service --> Repository[Repository Layer]
    Repository --> Database[(MySQL Database)]
    
    Controller --> Security[Security Layer]
    Security --> JWT[JWT Token Validation]
    
    subgraph "Core Modules"
        Order[Order Management]
        Inventory[Inventory Management]
        Customer[Customer Management]
        Supplier[Supplier Management]
        Payment[Payment Processing]
        Admin[Admin Management]
    end
    
    Controller --> Order
    Controller --> Inventory
    Controller --> Customer
    Controller --> Supplier
    Controller --> Payment
    Controller --> Admin
```

### Database Entity Relationship Diagram

```mermaid
erDiagram
    USERS ||--o| USER_PROFILES : has
    ORDERS ||--o{ ORDER_ITEMS : contains
    ORDERS ||--o{ PAYMENTS : has
    PRODUCTS ||--o{ ORDER_ITEMS : referenced_by
    PRODUCTS ||--o{ INVENTORY_MOVEMENTS : tracked_by
    PRODUCTS ||--o{ NOTIFICATIONS : triggers
    
    USERS {
        string username PK
        string password
        boolean enabled
    }
    
    USER_PROFILES {
        uuid id PK
        string username FK
        string email
        string firstName
        string lastName
        string address
        datetime createdAt
        datetime updatedAt
    }
    
    PRODUCTS {
        uuid id PK
        string name
        string sku UK
        string description
        double price
        int stockQuantity
        string warehouseLocation
        int reorderLevel
    }
    
    ORDERS {
        uuid id PK
        string username
        string status
        double totalAmount
        datetime createdAt
    }
    
    ORDER_ITEMS {
        uuid id PK
        uuid orderId FK
        uuid productId
        int quantity
        double priceAtPurchase
    }
    
    CUSTOMERS {
        uuid id PK
        string firstName
        string lastName
        string email UK
        string phone
        string address
        string status
        string customerType
        int totalOrders
        double totalSpent
        datetime createdAt
        datetime updatedAt
    }
    
    SUPPLIERS {
        uuid id PK
        string name
        string contactPerson
        string email UK
        string phone
        string address
        string status
        double rating
        int totalOrders
        double totalSpent
        datetime createdAt
        datetime updatedAt
    }
    
    PAYMENTS {
        uuid id PK
        uuid orderId
        string status
        decimal amount
        string paymentMethod
        string transactionReference UK
        string notes
        datetime paymentDate
        datetime createdAt
    }
    
    INVENTORY_MOVEMENTS {
        uuid id PK
        uuid productId
        int quantityChange
        string reason
        datetime timestamp
        string reference
    }
    
    NOTIFICATIONS {
        uuid id PK
        string type
        string severity
        string message
        datetime timestamp
        uuid productId
        string productName
        int currentStock
        int reorderLevel
        boolean isRead
        boolean isActive
    }
    
    AUDIT_LOGS {
        uuid id PK
        string action
        string username
        string entityType
        uuid entityId
        datetime timestamp
        string details
    }
```

### Complete Order Lifecycle Flow

```mermaid
stateDiagram-v2
    [*] --> OrderCreated: Customer places order
    OrderCreated --> StockValidation: Validate stock availability
    StockValidation --> InsufficientStock: Stock unavailable
    StockValidation --> StockAvailable: Stock available
    InsufficientStock --> [*]: Order rejected
    StockAvailable --> OrderPending: Order created
    OrderPending --> PaymentProcessing: Process payment
    PaymentProcessing --> PaymentFailed: Payment fails
    PaymentProcessing --> PaymentSuccess: Payment succeeds
    PaymentFailed --> OrderCancelled: Cancel order
    PaymentSuccess --> OrderPaid: Mark as paid
    OrderPaid --> OrderShipped: Ship order
    OrderShipped --> OrderDelivered: Mark delivered
    OrderDelivered --> [*]: Order complete
    OrderCancelled --> [*]: Order cancelled
```

### Inventory Management State Machine

```mermaid
stateDiagram-v2
    [*] --> InStock: Product added
    InStock --> LowStock: Stock below reorder level
    InStock --> OutOfStock: Stock depleted
    LowStock --> ReorderTriggered: Auto reorder
    LowStock --> InStock: Manual restock
    OutOfStock --> ReorderTriggered: Emergency reorder
    ReorderTriggered --> OnOrder: Order placed
    OnOrder --> InStock: Stock received
    OnOrder --> Delayed: Delivery delayed
    Delayed --> InStock: Stock received
    Delayed --> Cancelled: Order cancelled
    Cancelled --> [*]: Process ended
```

### User Role and Permission Matrix

```mermaid
graph TD
    subgraph "ADMIN Role"
        A1[Create/Update/Delete Products]
        A2[Manage Users]
        A3[View All Orders]
        A4[Manage Inventory]
        A5[View All Customers]
        A6[Manage Suppliers]
        A7[Process Payments]
        A8[View Reports]
        A9[System Configuration]
    end
    
    subgraph "USER Role"
        U1[View Products]
        U2[Create Orders]
        U3[View Own Orders]
        U4[View Own Profile]
        U5[Update Own Profile]
    end
    
    subgraph "Public Access"
        P1[Login]
        P2[Test Endpoints]
    end
```

### API Request Flow with Security

```mermaid
sequenceDiagram
    participant Client
    participant AuthFilter
    participant Controller
    participant Service
    participant Repository
    participant Database
    participant AuditLog
    
    Client->>AuthFilter: API Request + JWT Token
    AuthFilter->>AuthFilter: Validate JWT Token
    AuthFilter->>AuthFilter: Extract User Details
    AuthFilter->>Controller: Forward Request with Security Context
    
    Controller->>Controller: Check @PreAuthorize
    Controller->>Service: Call Business Logic
    Service->>Repository: Data Access
    Repository->>Database: SQL Query
    Database-->>Repository: Query Result
    Repository-->>Service: Entity Object
    Service-->>Controller: Business Response
    
    Controller->>AuditLog: Log Action
    Controller-->>Client: API Response
```

### Error Handling Flow

```mermaid
flowchart TD
    Start([API Request]) --> Process[Process Request]
    Process --> Success{Operation Success?}
    Success -->|Yes| ReturnSuccess[Return Success Response]
    Success -->|No| CheckErrorType{Error Type?}
    
    CheckErrorType -->|Validation Error| ValidationError[Return 400 Bad Request]
    CheckErrorType -->|Authentication Error| AuthError[Return 401 Unauthorized]
    CheckErrorType -->|Authorization Error| AuthzError[Return 403 Forbidden]
    CheckErrorType -->|Not Found| NotFoundError[Return 404 Not Found]
    CheckErrorType -->|Server Error| ServerError[Return 500 Internal Server Error]
    
    ValidationError --> LogError[Log Error Details]
    AuthError --> LogError
    AuthzError --> LogError
    NotFoundError --> LogError
    ServerError --> LogError
    
    LogError --> ReturnError[Return Error Response]
    ReturnSuccess --> End([End])
    ReturnError --> End
```

### Notification System Flow

```mermaid
flowchart TD
    Start([System Event]) --> CheckEvent{Event Type?}
    
    CheckEvent -->|Low Stock| LowStockCheck[Check Stock Level]
    CheckEvent -->|Order Created| OrderNotification[Order Notification]
    CheckEvent -->|Payment Failed| PaymentNotification[Payment Notification]
    CheckEvent -->|System Alert| SystemAlert[System Alert]
    
    LowStockCheck --> BelowThreshold{Below Reorder Level?}
    BelowThreshold -->|Yes| CreateLowStockAlert[Create Low Stock Alert]
    BelowThreshold -->|No| NoAction[No Action]
    
    CreateLowStockAlert --> SetSeverity[Set Severity Level]
    OrderNotification --> SetSeverity
    PaymentNotification --> SetSeverity
    SystemAlert --> SetSeverity
    
    SetSeverity --> StoreNotification[Store in Database]
    StoreNotification --> SendAlert[Send Alert to Admin]
    SendAlert --> MarkActive[Mark as Active]
    MarkActive --> End([Process Complete])
    NoAction --> End
```

### Authentication Flow

```mermaid
sequenceDiagram
    participant Client
    participant AuthController
    participant AuthManager
    participant JwtUtils
    participant Database
    
    Client->>AuthController: POST /auth/login (username, password)
    AuthController->>AuthManager: authenticate(credentials)
    AuthManager->>Database: validate user
    Database-->>AuthManager: user details + roles
    AuthManager-->>AuthController: authentication success
    AuthController->>JwtUtils: generateToken(userDetails)
    JwtUtils-->>AuthController: JWT token
    AuthController-->>Client: LoginResponse (token, roles)
    
    Note over Client: Store JWT token for future requests
    
    Client->>AuthController: API request with Bearer token
    AuthController->>JwtUtils: validateToken(token)
    JwtUtils-->>AuthController: validation result
    AuthController-->>Client: API response
```

### Order Processing Flow

```mermaid
flowchart TD
    Start([Customer Places Order]) --> Validate{Validate Stock}
    Validate -->|Insufficient Stock| Error[Return Error]
    Validate -->|Sufficient Stock| CreateOrder[Create Order]
    CreateOrder --> ReduceStock[Reduce Stock Quantities]
    ReduceStock --> RecordMovement[Record Inventory Movement]
    RecordMovement --> CreateItems[Create Order Items]
    CreateItems --> CalculateTotal[Calculate Total Amount]
    CalculateTotal --> ProcessPayment[Process Payment]
    ProcessPayment --> UpdateStatus[Update Order Status]
    UpdateStatus --> End([Order Complete])
    
    Error --> End
```

### Inventory Management Flow

```mermaid
flowchart TD
    Start([Inventory Operation]) --> CheckType{Operation Type}
    
    CheckType -->|Sale| SaleFlow[Order Processing]
    CheckType -->|Purchase| PurchaseFlow[Stock Addition]
    CheckType -->|Adjustment| AdjustmentFlow[Manual Adjustment]
    
    SaleFlow --> ReduceStock[Reduce Stock]
    PurchaseFlow --> AddStock[Add Stock]
    AdjustmentFlow --> AdjustStock[Adjust Stock]
    
    ReduceStock --> RecordMovement[Record Movement]
    AddStock --> RecordMovement
    AdjustStock --> RecordMovement
    
    RecordMovement --> CheckLowStock{Check Low Stock}
    CheckLowStock -->|Below Threshold| GenerateAlert[Generate Low Stock Alert]
    CheckLowStock -->|Above Threshold| UpdateInventory[Update Inventory]
    
    GenerateAlert --> UpdateInventory
    UpdateInventory --> End([Operation Complete])
```

### User Management Flow

```mermaid
sequenceDiagram
    participant Admin
    participant AdminController
    participant UserDetailsManager
    participant UserProfileRepository
    participant Database
    
    Admin->>AdminController: POST /api/admin/add-user
    AdminController->>AdminController: Validate input
    AdminController->>UserDetailsManager: Check if user exists
    UserDetailsManager->>Database: Query user
    Database-->>UserDetailsManager: User exists check
    UserDetailsManager-->>AdminController: User status
    
    alt User doesn't exist
        AdminController->>UserDetailsManager: Create user with role
        UserDetailsManager->>Database: Insert user
        AdminController->>UserProfileRepository: Create user profile
        UserProfileRepository->>Database: Insert profile
        AdminController-->>Admin: Success response
    else User exists
        AdminController-->>Admin: Conflict error
    end
```

### Payment Processing Flow

```mermaid
flowchart TD
    Start([Payment Request]) --> ValidateOrder{Validate Order}
    ValidateOrder -->|Invalid| Error[Return Error]
    ValidateOrder -->|Valid| CreatePayment[Create Payment Record]
    CreatePayment --> ProcessPayment{Process Payment}
    ProcessPayment -->|Success| UpdateStatus[Update Payment Status]
    ProcessPayment -->|Failed| LogFailure[Log Failure]
    UpdateStatus --> UpdateOrder[Update Order Status]
    UpdateOrder --> End([Payment Complete])
    LogFailure --> End
    Error --> End
```

### Low Stock Alert Flow

```mermaid
flowchart TD
    Start([Stock Check]) --> GetProducts[Get All Products]
    GetProducts --> CheckStock{Check Stock vs Reorder Level}
    CheckStock -->|Above Threshold| NoAction[No Action Required]
    CheckStock -->|Below Threshold| GenerateAlert[Generate Low Stock Alert]
    GenerateAlert --> CreateNotification[Create Notification Record]
    CreateNotification --> TriggerReorder[Trigger Reorder Process]
    TriggerReorder --> RecordMovement[Record Reorder Movement]
    RecordMovement --> End([Process Complete])
    NoAction --> End
```

## Security Implementation

### JWT Token Structure
- **Header**: Algorithm and token type
- **Payload**: User claims (username, roles, expiration)
- **Signature**: HMAC SHA-256 signature

### Security Configuration
- **CORS**: Enabled for cross-origin requests
- **CSRF**: Disabled for API usage
- **Session Management**: Stateless (JWT-based)
- **Password Encoding**: BCrypt with strength 10

### Protected Endpoints
- All `/api/*` endpoints require authentication
- Admin-only endpoints use `@PreAuthorize("hasRole('ADMIN')")`
- Public endpoints: `/auth/login`, `/auth/test`

## Technology Stack

### Backend Technologies
- **Spring Boot 3.4.1**: Main framework
- **Spring Security**: Authentication and authorization
- **Spring Data JPA**: Data access layer
- **Hibernate**: ORM implementation
- **MySQL Connector**: Database connectivity
- **JWT (jjwt)**: Token-based authentication
- **Lombok**: Code generation
- **Jakarta Persistence**: JPA annotations

### Database
- **MySQL 8.0**: Primary database
- **Connection Pool**: HikariCP (default)
- **Dialect**: MySQL8Dialect

### Build & Development
- **Maven**: Build automation
- **Java 17**: Runtime environment
- **Spring Boot Maven Plugin**: Application packaging

## Configuration

### Application Properties
```properties
# Database Configuration
spring.datasource.url=jdbc:mysql://localhost:3306/inventory-mgmt
spring.datasource.username=root
spring.datasource.password=admin

# JWT Configuration
spring.app.jwtSecret=mySecretKey123456789012345678901234567890123456789012345678901234567890
spring.app.jwtExpirationMs=86400000

# JPA Configuration
spring.jpa.hibernate.ddl-auto=none
spring.jpa.show-sql=true
```

### Default Users
- **Admin**: username: `admin`, password: `admin123`
- **User**: username: `user1`, password: `password1`

## API Testing

### Authentication
1. Login with credentials to get JWT token
2. Include token in Authorization header: `Bearer <token>`
3. Use token for all protected endpoints

### Sample API Calls
```bash
# Login
curl -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}'

# Get all products (with token)
curl -X GET http://localhost:8080/api/products \
  -H "Authorization: Bearer <your-jwt-token>"
```

## Future Enhancements

### Planned Features
- Email notifications for low stock
- Advanced reporting and analytics
- Bulk operations for inventory
- Real-time dashboard
- Mobile application support
- Integration with external payment gateways
- Advanced search and filtering
- Data export/import capabilities

### Technical Improvements
- Caching implementation (Redis)
- Message queuing for async operations
- Microservices architecture
- API versioning
- Comprehensive logging and monitoring
- Performance optimization
- Unit and integration testing

## Quick Start Guide

### Prerequisites
- Java 17 or higher
- MySQL 8.0 or higher
- Maven 3.6 or higher

### Setup Instructions

1. **Clone and Navigate**
   ```bash
   cd inventory-mgmt
   ```

2. **Database Setup**
   ```bash
   # Run the database setup script
   ./setup-database.sh  # On Linux/Mac
   # or
   setup-database.bat   # On Windows
   ```

3. **Configure Database**
   - Update `src/main/resources/application.properties` with your MySQL credentials
   - Ensure MySQL is running on `localhost:3306`
   - Create database `inventory-mgmt`

4. **Build and Run**
   ```bash
   mvn clean install
   mvn spring-boot:run
   ```

5. **Access the Application**
   - API Base URL: `http://localhost:8080`
   - Default Admin: username: `admin`, password: `admin123`
   - Default User: username: `user1`, password: `password1`

### Testing the API

1. **Login to get JWT token**
   ```bash
   curl -X POST http://localhost:8080/auth/login \
     -H "Content-Type: application/json" \
     -d '{"username":"admin","password":"admin123"}'
   ```

2. **Use the token for protected endpoints**
   ```bash
   curl -X GET http://localhost:8080/api/products \
     -H "Authorization: Bearer YOUR_JWT_TOKEN"
   ```

### Key Endpoints to Test

- **Authentication**: `POST /auth/login`
- **Products**: `GET /api/products`
- **Inventory**: `GET /api/inventory`
- **Orders**: `POST /api/orders`
- **Admin**: `GET /api/admin/get-all-users`

---

## Summary

This comprehensive documentation covers the complete flow of the Inventory Management System, including:

✅ **System Architecture** - Complete technical overview  
✅ **Database Schema** - Entity relationships and structure  
✅ **Authentication Flow** - JWT-based security implementation  
✅ **Business Flows** - Order processing, inventory management, user management  
✅ **API Documentation** - All endpoints with descriptions  
✅ **Flow Diagrams** - Visual representations of all major processes  
✅ **Security Implementation** - Role-based access control details  
✅ **Quick Start Guide** - Setup and testing instructions  

The system is designed to be enterprise-ready with proper security, scalability, and maintainability in mind. All flows are documented with both textual descriptions and visual Mermaid diagrams for easy understanding and implementation.