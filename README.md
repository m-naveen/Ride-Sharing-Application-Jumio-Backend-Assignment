# Ride-Sharing Application — Jumio Backend Assignment

A production-grade Spring Boot REST API implementing a ride-sharing backend system.

---

## Tech Stack

| Layer | Technology |
|---|---|
| Language | Java 17 |
| Framework | Spring Boot 3.2 |
| Database | H2 (in-memory) |
| ORM | Spring Data JPA / Hibernate |
| Build | Maven |
| Testing | JUnit 5, Mockito, MockMvc |
| Utilities | Lombok |

---

## How to Run

### Prerequisites
- Java 17+ installed
- Maven 3.6+ installed

### Steps

```bash
# 1. Clone / unzip the project
cd rideshare

# 2. Build and run tests
mvn clean test

# 3. Start the server
mvn spring-boot:run
```

Server starts at: `http://localhost:8080`

H2 Console (DB browser): `http://localhost:8080/h2-console`
- JDBC URL: `jdbc:h2:mem:ridesharedb`
- Username: `sa`
- Password: *(leave blank)*

---

## Seeded Data (loaded automatically on startup)

### Riders
| ID | Name | Email |
|----|------|-------|
| 1 | Naveen Kumar | naveen@example.com |
| 2 | Priya Sharma | priya@example.com |

### Drivers
| ID | Name | Vehicle | Location |
|----|------|---------|----------|
| 1 | Ramesh Patil | Honda City (SEDAN) | Pune centre |
| 2 | Suresh Jadhav | Toyota Innova (SUV) | Pune north |
| 3 | Mahesh Kale | Bajaj RE (AUTO_RICKSHAW) | Pune west |

---

## API Reference

### Users (Riders)

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/users/register` | Register a new rider |
| GET | `/api/users/{id}` | Get rider by ID |
| GET | `/api/users` | List all riders |
| PUT | `/api/users/{id}` | Update rider profile |

### Drivers

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/drivers/register` | Register a new driver + vehicle |
| GET | `/api/drivers/{id}` | Get driver by ID |
| GET | `/api/drivers` | List all drivers |
| GET | `/api/drivers/available` | List available drivers |
| PUT | `/api/drivers/{id}` | Update driver profile |
| PATCH | `/api/drivers/{id}/location?lat=&lng=` | Update GPS location |
| PATCH | `/api/drivers/{id}/availability?available=` | Toggle availability |

### Rides

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/rides/request` | Request a ride (auto-matches driver) |
| GET | `/api/rides/{id}` | Get ride details |
| GET | `/api/rides/user/{userId}` | All rides for a rider |
| GET | `/api/rides/driver/{driverId}` | All rides for a driver |
| PATCH | `/api/rides/{id}/status` | Update ride status |
| GET | `/api/rides/{id}/location` | Real-time driver location |
| GET | `/api/rides/fare/estimate` | Fare estimate before booking |

### Payments

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/payments/pay` | Process payment for completed ride |
| GET | `/api/payments/ride/{rideId}` | Get payment details for a ride |

---

## Ride Status Flow

```
REQUESTED → ACCEPTED → IN_PROGRESS → COMPLETED → PAYMENT_COLLECTED
                  ↘          ↘
               CANCELLED   CANCELLED
```

---

## Business Logic Highlights

### Driver Matching Algorithm
- Filters available drivers by vehicle type preference (falls back to any type if none match)
- Ranks candidates using a composite score:
  ```
  score = distance_km - (rating × 0.5)
  ```
  Lower score = better match. Proximity is primary; rating is a tiebreaker.

### Fare Calculation
```
fare = (baseFare + pricePerKm × distanceKm) × surgeFactor − discount
```
- Base fare: ₹20
- Per km: ₹12
- Surge multiplier: 1.5× during peak hours
- Peak hours: 07:00–10:00 and 17:00–21:00

### Promo Codes
| Code | Discount |
|------|----------|
| FIRST10 | ₹10 off |
| SAVE20 | ₹20 off |
| JUMIO50 | ₹50 off |
| WELCOME | ₹15 off |

### Distance Calculation
Uses the **Haversine formula** for accurate great-circle distance between GPS coordinates.

---

## Happy Path — Quick Test

```bash
# 1. Estimate fare
GET /api/rides/fare/estimate?pickupLat=18.5204&pickupLon=73.8567&destLat=18.6500&destLon=73.9200&promoCode=SAVE20

# 2. Request ride (seeded rider id=1, drivers already available)
POST /api/rides/request
{ "riderId": 1, "pickupLatitude": 18.5204, "pickupLongitude": 73.8567,
  "destinationLatitude": 18.6500, "destinationLongitude": 73.9200, "promoCode": "SAVE20" }

# 3. Start ride
PATCH /api/rides/1/status  →  { "status": "IN_PROGRESS" }

# 4. Complete ride
PATCH /api/rides/1/status  →  { "status": "COMPLETED" }

# 5. Pay
POST /api/payments/pay  →  { "rideId": 1, "userId": 1, "paymentMethod": "UPI" }
```

---

## Project Structure

```
src/main/java/com/jumio/rideshare/
├── config/          # DataSeeder (startup data)
├── controller/      # REST controllers (User, Driver, Ride, Payment)
├── dto/             # Request/Response objects
├── entity/          # JPA entities (User, Driver, Vehicle, Ride, Payment)
├── enums/           # RideStatus, VehicleType, PaymentStatus
├── exception/       # Custom exceptions + GlobalExceptionHandler
├── repository/      # Spring Data JPA repositories
├── service/         # Business logic (Matching, Fare, Payment, Ride)
└── util/            # DistanceUtils (Haversine), PromoCodeUtils

src/test/java/com/jumio/rideshare/
├── service/         # Unit tests (Distance, Fare, Matching)
└── integration/     # Integration tests (Ride lifecycle, Payment flow)
```

---

## Design Decisions

- **H2 in-memory DB** — used as permitted by assignment; swap datasource config for PostgreSQL/MySQL in production
- **Auth skipped** — mocked as per assignment instructions
- **Atomic payments** — `@Transactional` ensures wallet debit and driver credit happen together or not at all
- **Status validation** — invalid transitions (e.g. COMPLETED → IN_PROGRESS) return 400 with a descriptive error
- **Fallback matching** — if no driver with the preferred vehicle type is available, falls back to any available driver rather than failing the request
