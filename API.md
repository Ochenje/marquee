
# Marquee REST API Documentation

## 1. Overview

Marquee is a Java-based REST API for managing films, genres, and film screenings.

The API uses HTTP methods to perform operations and JSON for request and response bodies.

It follows a layered architecture consisting of HTTP handlers, services, repositories, domain models, and database infrastructure.

## 2. Base URL

When running locally, the default base URL is:

```text
http://localhost:8080
```

The server port can be configured using the `PORT` environment variable.

## 3. Resources and Endpoints

| Resource | Method | Endpoint | Description |
|---|---|---|---|
| Films | GET | `/films` | Film collection (pending) |
| Films | POST | `/films` | Create film (pending) |
| Film | GET | `/films/{id}` | Retrieve film (pending) |
| Film | PUT | `/films/{id}` | Update film (pending) |
| Film | DELETE | `/films/{id}` | Delete film (pending) |
| Genres | GET | `/genres` | List genres |
| Genres | POST | `/genres` | Create genre |
| Genre | DELETE | `/genres/{id}` | Delete genre |
| Screenings | GET | `/screenings` | List screenings |
| Screenings | POST | `/screenings` | Create screening |
| Screening | GET | `/screenings/{id}` | Retrieve screening |
| Screening | PUT | `/screenings/{id}` | Update screening |
| Screening | DELETE | `/screenings/{id}` | Delete screening |

**Implementation note:** Film routes are registered in the router, but currently return `501 Not Implemented` until Film functionality is connected. Genre and Screening routes are connected to their service and repository layers.

## 4. Genres

### 4.1 List genres

Retrieves all available genres.

**Request**

```http
GET /genres
```

**Success response: `200 OK`**

Returns a JSON array of genres.

Example:

```json
[
  {
    "genre_id": 1,
    "name": "Thriller"
  },
  {
    "genre_id": 2,
    "name": "Comedy"
  }
]
```

### 4.2 Create a genre

Creates a new genre.

**Request**

```http
POST /genres
Content-Type: application/json
```

**Request body**

```json
{
  "name": "Thriller"
}
```

**Success response: `201 Created`**

Returns the created genre.

**Possible error responses**

| Status | Reason |
|---|---|
| 400 | Missing, blank, or invalid genre name |
| 409 | A genre with the same name already exists |

Genre names are trimmed before being stored. Duplicate checking is case-insensitive.

### 4.3 Delete a genre

Deletes a genre using its ID.

**Request**

```http
DELETE /genres/{id}
```

Example:

```http
DELETE /genres/1
```

**Success response: `204 No Content`**

No response body is returned.

**Possible error responses**

| Status | Reason |
|---|---|
| 400 | Invalid resource ID |
| 404 | Genre does not exist |

Deleting a genre also removes its associated relationships from the `film_genres` table through the database's cascading foreign key.

## 5. Screenings

### 5.1 List screenings

Retrieves screenings with optional pagination and filtering.

**Request**

```http
GET /screenings
```

**Query parameters**

| Parameter | Description | Default |
|---|---|---|
| `page` | Requested page number | 1 |
| `per_page` | Number of results per page | 20 |
| `film` | Filter by film ID | No filter |
| `venue` | Filter by venue | No filter |
| `date` | Filter by screening date | No filter |

The page number and page size must be positive integers. The maximum page size is 100.

**Examples**

Retrieve all screenings:

```http
GET /screenings
```

Retrieve the first page with 10 results:

```http
GET /screenings?page=1&per_page=10
```

Filter by venue:

```http
GET /screenings?venue=Main%20Hall
```

Filter by film:

```http
GET /screenings?film=1
```

Filter by date:

```http
GET /screenings?date=2025-12-01
```

Combine filters:

```http
GET /screenings?film=1&venue=Main%20Hall&page=1&per_page=10
```

**Success response: `200 OK`**

Returns a JSON object containing pagination information and the matching screenings.

Example:

```json
{
  "page": 1,
  "per_page": 20,
  "total": 1,
  "screenings": [
    {
      "screening_id": 1,
      "film_id": 1,
      "film_title": "Example Film",
      "venue": "Main Hall",
      "screening_time": "2025-12-01T19:30:00Z"
    }
  ]
}
```

### 5.2 Create a screening

Creates a screening for an existing film.

**Request**

```http
POST /screenings
Content-Type: application/json
```

**Request body**

```json
{
  "film_id": 1,
  "venue": "Main Hall",
  "screening_time": "2025-12-01T19:30:00Z"
}
```

The screening time must be a valid ISO-8601 date-time containing an offset or timezone.

**Success response: `201 Created`**

Returns the created screening, including its generated ID and associated film title.

**Possible error responses**

| Status | Reason |
|---|---|
| 400 | Missing or invalid fields, or invalid screening time |
| 404 | Referenced film does not exist |

### 5.3 Retrieve a screening

Retrieves a screening by its ID.

**Request**

```http
GET /screenings/{id}
```

Example:

```http
GET /screenings/1
```

**Success response: `200 OK`**

Returns the requested screening as JSON.

**Possible error responses**

| Status | Reason |
|---|---|
| 400 | Invalid resource ID |
| 404 | Screening does not exist |

### 5.4 Update a screening

Updates an existing screening.

**Request**

```http
PUT /screenings/{id}
Content-Type: application/json
```

**Request body**

```json
{
  "film_id": 1,
  "venue": "Studio B",
  "screening_time": "2025-12-02T20:00:00Z"
}
```

**Success response: `200 OK`**

Returns the updated screening.

**Possible error responses**

| Status | Reason |
|---|---|
| 400 | Invalid request data |
| 404 | Screening or referenced film does not exist |

### 5.5 Delete a screening

Deletes a screening by its ID.

**Request**

```http
DELETE /screenings/{id}
```

Example:

```http
DELETE /screenings/1
```

**Success response: `204 No Content`**

No response body is returned.

**Possible error responses**

| Status | Reason |
|---|---|
| 400 | Invalid resource ID |
| 404 | Screening does not exist |

## 6. Films

Film routes are registered in the API router.

In the current server bootstrap, Film functionality has not yet been connected. Requests to Film routes return:

**Response: `501 Not Implemented`**

```json
{
  "error": {
    "code": 501,
    "message": "Film endpoints are not implemented yet",
    "details": [
      "Film functionality is pending"
    ]
  }
}
```

Film endpoint behavior and request formats will be documented when the Film handlers are integrated.

## 7. HTTP Status Codes

The API uses standard HTTP status codes.

| Status | Meaning |
|---|---|
| `200 OK` | Request completed successfully |
| `201 Created` | Resource created successfully |
| `204 No Content` | Request succeeded without a response body |
| `400 Bad Request` | Invalid input or malformed request |
| `404 Not Found` | Route or resource does not exist |
| `405 Method Not Allowed` | HTTP method is not supported |
| `409 Conflict` | Request conflicts with existing data |
| `500 Internal Server Error` | Unexpected server-side error |
| `501 Not Implemented` | Endpoint functionality is not implemented |

## 8. Error Response Format

Errors use a consistent JSON envelope.

Example:

```json
{
  "error": {
    "code": 400,
    "message": "Validation failed",
    "details": [
      "A field contains an invalid value"
    ]
  }
}
```

The `details` array provides additional information when available.

## 9. Data Integrity

The API uses SQLite foreign key constraints to maintain relationships between resources.

The database contains four tables:

- `films`
- `genres`
- `film_genres`
- `screenings`

The `film_genres` table implements a many-to-many relationship between films and genres.

Deleting a film cascades to its associated screenings and film-genre relationships. Deleting a genre cascades to its associated film-genre relationships.

## 10. Testing

The API can be tested using:

- Automated integration tests in the Maven test suite.
- Postman using `collection/marquee.postman_collection.json`.
- Any HTTP client capable of sending JSON requests.

Run the automated tests:

```bash
mvn clean test
```

For additional setup and execution instructions, see `README.md`.
