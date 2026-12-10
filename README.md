# Airport Manager

A Spring Boot REST API for managing airports, routes, flights, aircraft and passenger
bookings, with JWT authentication and Google sign-in.

## Tech stack
Java 17 · Spring Boot 3.5.6 · Spring Security 6 · Spring Data JPA · PostgreSQL ·
MapStruct · Lombok · springdoc-openapi · JJWT

## Prerequisites
- JDK 17+
- PostgreSQL (local install or Docker)
- Maven 3.9+ (or the bundled `./mvnw`)

## Running locally
Create a database named `airportManager` and update the connection settings in
`src/main/resources/application.properties` to match your local PostgreSQL instance
(`spring.datasource.url`, `spring.datasource.username`, `spring.datasource.password`).

```bash
docker run -d --name airport-db -e POSTGRES_PASSWORD=postgres -p 5432:5432 postgres:16-alpine
./mvnw spring-boot:run
```

On startup, Hibernate recreates the schema (`spring.jpa.hibernate.ddl-auto=create-drop`)
and `src/main/resources/db/test-data.sql` seeds it with sample data.

## API documentation
Swagger UI: http://localhost:8080/swagger-ui.html

## Domain model
Airport → Route → Flight → Booking → PassengerProfile

## Roles
`ADMIN` manages reference data · `EMPLOYEE` manages flights and bookings ·
`PASSENGER` books and views their own flights
