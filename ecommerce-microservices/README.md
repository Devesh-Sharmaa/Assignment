# E-Commerce Microservices Project

This project simulates an e-commerce inventory and order system using two Spring Boot microservices: `inventory-service` and `order-service`.

## 🏗️ Project Structure

- **inventory-service**: Manages product stock, batches, and exposes APIs to query and update inventory.
- **order-service**: Handles order placement and communicates with `inventory-service` to reserve stock.

## 🛠️ Technologies Used

- **Java 17**
- **Spring Boot 3.2.0**
- **Spring Data JPA**
- **H2 Database** (In-Memory)
- **Liquibase** (Database Schema & Data Management)
- **RestTemplate** (Inter-service communication)
- **Maven** (Build tool)
- **JUnit 5 & Mockito** (Testing)
- **Jakarta Validation** (DTO Validation)

## 🚀 Setup and Running

### Prerequisites
- Java 17 installed
- Maven installed

### 1. Clone & Build
```bash
git clone <repository-url>
cd ecommerce-microservices
mvn clean install
```
*This command will build both services and run all unit/integration tests.*

### 2. Run Inventory Service
Open a terminal:
```bash
cd inventory-service
mvn spring-boot:run
```
*Starts on port **8081***.

### 3. Run Order Service
Open another terminal:
```bash
cd order-service
mvn spring-boot:run
```
*Starts on port **8082***.

---

## 📚 API Documentation (Swagger UI)

Interactive API documentation is available when the services are running:

*   **Inventory Service**: [http://localhost:8081/swagger-ui.html](http://localhost:8081/swagger-ui.html)
*   **Order Service**: [http://localhost:8082/swagger-ui.html](http://localhost:8082/swagger-ui.html)

---

## 📡 API Endpoints (Quick Reference)

### Inventory Service (Port 8081)

#### 1. Get Product Inventory
*   **URL**: `GET /inventory/{productId}`
*   **Response**: Lists batches sorted by expiry date (ASC).
*   **404 Not Found**: If product does not exist.

#### 2. Update Inventory (Internal)
*   **URL**: `POST /inventory/update`
*   **Body** (Strict Validation):
    ```json
    {
      "productId": 1001,
      "quantity": 2
    }
    ```
*   **Constraints**:
    *   `productId`: Not Null
    *   `quantity`: Min(1)
    *   **Unknown Fields**: Rejected (400 Bad Request)

---

### Order Service (Port 8082)

#### 1. Place Order
*   **URL**: `POST /order`
*   **Body** 
    ```json
    {
      "productId": 1001,
      "quantity": 2
    }
    ```
*   **Response**:
    ```json
    {
      "orderId": 1000,
      "status": "PLACED",
      "message": "Order placed. Inventory reserved."
    }
    ```
*   **Error Responses**:
    *   **400 Bad Request**: Missing fields, quantity <= 0, or unknown JSON fields.
    *   **400 Bad Request**: Insufficient Stock.
    *   **404 Not Found**: Product does not exist.

---

## 🧪 Testing Instructions

### A. Automated Tests (JUnit)
You can run the automated test suite which includes Unit Tests (Service Layer) and Integration Tests (Controller + DB).

**Run All Tests:**
```bash
mvn test
```

---

## 💾 Database Console
Access the H2 In-Memory Database to inspect tables directly.

*   **Inventory DB**: `http://localhost:8081/h2-console`
    *   JDBC URL: `jdbc:h2:mem:inventorydb`
*   **Order DB**: `http://localhost:8082/h2-console`
    *   JDBC URL: `jdbc:h2:mem:orderdb`
*   **User**: `sa`
*   **Password**: `password`
