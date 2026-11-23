# Marquee – Film Screening REST API

## Project Overview

Marquee is a Java-based REST API for managing films, genres, and film screenings.

The API provides endpoints for creating, viewing, updating, and deleting resources. It uses HTTP methods and status codes to communicate the outcome of client requests.

## Technologies

- Java 25
- Maven
- SQLite
- SQLite JDBC
- Gson for JSON processing
- JUnit 5 for testing
- Java built-in HTTP server

## Prerequisites

Before running the project, ensure you have:

- Java Development Kit (JDK) 25 or later
- Apache Maven 3.9 or later
- Git

Verify your installations:

```bash
java -version
mvn -version
```

## Database

Marquee uses SQLite for persistent data storage.

The database schema is defined in `sql/schema.sql`. It creates four tables:

- `films` – stores film information.
- `genres` – stores available film genres.
- `film_genres` – connects films and genres through a many-to-many relationship.
- `screenings` – stores scheduled film screenings.

Initial demonstration data is provided in `sql/seed.sql`.

The schema uses primary keys, foreign keys, unique constraints, and cascading deletes to maintain referential integrity.

## Project Structure

```text
marquee/
├── sql/
│   ├── schema.sql
│   └── seed.sql
├── collection/
│   └── marquee.postman_collection.json
├── src/
│   ├── main/java/tech/kood/marquee/
│   │   ├── Main.java
│   │   ├── domain/
│   │   ├── http/
│   │   ├── infrastructure/
│   │   ├── repository/
│   │   └── service/
│   └── test/java/tech/kood/marquee/
├── pom.xml
├── README.md
├── API.md
└── ERD.md
```

## Build and Test

Compile the project and run the automated tests:

```bash
mvn clean test
```

