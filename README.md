Spring Boot Reservation System

Overview
--------
This project is a high-performance reservation system built with Java 11 + Spring Boot 2.7.
It allows users to view available time slots, reserve a slot, cancel a reservation, and retrieve reservation details.

The project is structured to demonstrate professional architecture, separation of concerns, and design patterns.

Project Structure
-----------------
src/main/java/com/example/demo
│
├── controller       # REST endpoints
├── service          # Business logic
├── repository       # Data access layer (Spring Data JPA)
├── model            # Database entities
├── dto              # API request/response objects
├── exception        # Custom exceptions and handlers
├── config           # App configuration (Swagger, DB)
└── util             # Utility classes (optional)

Database Schema
---------------
The database is preloaded using slots_db.sql:

Tables:
- available_slots – stores all time slots
- users – stores user information
- reservations – links users to reserved slots (created later)

Example data is included in slots_db.sql for testing.

Running the Project
------------------
1. Build the project
   mvn clean install

2. Run the Spring Boot application
   mvn spring-boot:run

3. Access H2 Console
   URL: http://localhost:8080/h2-console
   JDBC URL: jdbc:h2:mem:testdb
   Username: sa
   Password: (leave empty)

API Endpoints (Planned)
----------------------
1. Create Reservation - POST /api/reservations
2. Get Reservation Details - GET /api/reservations/{id}
3. Cancel Reservation - DELETE /api/reservations/cancel/{id}
4. Get Available Slots - GET /api/slots/available?limit={limit}

> DTOs will be used to decouple database entities from API responses.

Design Patterns and Considerations
----------------------------------
- Service Layer: Singleton (managed by Spring)
- Reservation Logic: Transactional and concurrency-safe (to avoid double-booking)
- Repository Layer: DAO pattern (Spring Data JPA)
- DTO + Mapper: Decouples internal entities from API responses
- Global Exception Handling: Consistent error responses using @ControllerAdvice
- Optional Caching: Strategy pattern for future Redis integration

Future Enhancements
------------------
- JWT Authentication for secure API access
- Additional CRUD endpoints for slots and users
- Caching with Redis for performance
- Docker containerization for easy deployment
