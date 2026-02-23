# Pizza Order Service - Spring Boot + Temporal

A sample Spring Boot 4 application demonstrating Temporal workflow integration for pizza order processing.

## Overview

This project showcases how to integrate [Temporal](https://temporal.io/) with Spring Boot 4 **without** using the Temporal Spring Boot Starter (which doesn't support Spring Boot 4 yet). It implements a pizza ordering workflow that:

1. Receives pizza orders via REST API
2. Calculates delivery distance
3. Validates service area (rejects orders > 25km away)
4. Processes billing with automatic discounts ($5 off orders over $30)
5. Returns order confirmation

## Tech Stack

- **Java 21**
- **Spring Boot 4.0.2**
- **Temporal SDK 1.31.0**
- **Lombok**
- **Maven**

## Project Structure

```
src/main/java/org/example/pizzaworkflow/
├── Application.java                 # Spring Boot entry point
├── config/
│   └── TemporalConfig.java          # Temporal client & worker configuration
├── controller/
│   └── PizzaOrderController.java    # REST API endpoint
├── exceptions/
│   ├── InvalidChargeAmountException.java
│   └── OutOfServiceAreaException.java
├── model/
│   ├── Address.java
│   ├── Bill.java
│   ├── Customer.java
│   ├── Distance.java
│   ├── OrderConfirmation.java
│   ├── Pizza.java
│   └── PizzaOrder.java
└── wf/
    ├── Constants.java               # Task queue name
    ├── PizzaActivities.java         # Activity interface
    ├── PizzaActivitiesImpl.java     # Activity implementation
    ├── PizzaWorkflow.java           # Workflow interface
    └── PizzaWorkflowImpl.java       # Workflow implementation
```

## Prerequisites

- Java 21
- Maven 3.9+
- Docker & Docker Compose (for Temporal server)

## Starting Temporal Server

1. Clone the Temporal samples-server repository:
   ```bash
   git clone https://github.com/temporalio/samples-server.git
   cd samples-server
   ```

2. Start Temporal with PostgreSQL:
   ```bash
   docker-compose -f compose/docker-compose-postgres.yml up -d
   ```

3. Temporal Web UI will be available at: http://localhost:8080

## Building the Application

```bash
mvn clean compile
```

## Running the Application

```bash
mvn spring-boot:run
```

The application starts on port **8090** (configured in `application.yml`).

## API Usage

### Order Pizza

**Endpoint:** `POST /api/pizza/order`

**Request:**
```bash
curl -X POST http://localhost:8090/api/pizza/order \
  -H "Content-Type: application/json" \
  -d '{
    "orderNumber": "XD001",
    "customer": {
      "customerID": 8675309,
      "name": "Lisa Anderson",
      "email": "lisa@example.com",
      "phone": "555-555-0000"
    },
    "items": [
      {"description": "Large, with mushrooms and onions", "price": 1500},
      {"description": "Small, with pepperoni", "price": 1200}
    ],
    "isDelivery": true,
    "address": {
      "line1": "742 Evergreen Terrace",
      "line2": "Apartment 221B",
      "city": "Albuquerque",
      "state": "NM",
      "postalCode": "87101"
    }
  }'
```

**Response:**
```json
{
  "orderNumber": "XD001",
  "status": "SUCCESS",
  "confirmationNumber": "P24601",
  "billingTimestamp": 1740340000,
  "amount": 2200
}
```

> **Note:** Prices are in cents. The example order totals $27.00, and since it's over $30.00, a $5.00 discount is applied, resulting in a final charge of $22.00 (2200 cents).

## Workflow Details

### Pizza Workflow

The `PizzaWorkflow` orchestrates the order process:

1. **Calculate total price** - Sums up all pizza items
2. **Get distance** - Calls `getDistance` activity to determine delivery distance
3. **Validate service area** - Fails if delivery distance > 25km
4. **Simulate preparation** - 3-second delay (simulates pizza preparation)
5. **Send bill** - Calls `sendBill` activity to process payment

### Activities

| Activity | Description |
|----------|-------------|
| `getDistance` | Calculates distance to customer address (simulated) |
| `sendBill` | Processes payment and applies discounts |

### Retry Policy

Activities are configured with:
- Start-to-close timeout: 5 seconds
- Maximum retry interval: 10 seconds

## Configuration

Application configuration in `src/main/resources/application.yml`:

```yaml
server:
  port: 8090
  shutdown: graceful

spring:
  application:
    name: Pizza Order Service
```

## Architecture

```
┌─────────────┐     ┌─────────────────┐     ┌─────────────────┐
│   Client    │────▶│  REST API       │────▶│  Temporal       │
│  (curl/UI)  │     │  (Spring Boot)  │     │  WorkflowClient │
└─────────────┘     └─────────────────┘     └────────┬────────┘
                                                     │
                                                     ▼
                                            ┌─────────────────┐
                                            │ Temporal Server │
                                            │   (Docker)      │
                                            └────────┬────────┘
                                                     │
                                                     ▼
                                            ┌─────────────────┐
                                            │     Worker      │
                                            │ (Spring Bean)   │
                                            └────────┬────────┘
                                                     │
                              ┌──────────────────────┴──────────────────────┐
                              ▼                                             ▼
                    ┌─────────────────┐                           ┌─────────────────┐
                    │  PizzaWorkflow  │                           │ PizzaActivities │
                    └─────────────────┘                           └─────────────────┘
```

## License

This project is for educational purposes.

