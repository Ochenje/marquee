# Marquee REST API Documentation

## Overview

Marquee provides a REST API for managing films, genres, and film screenings.

The API uses JSON for request and response bodies and standard HTTP methods and status codes.

## Base URL

```text
http://localhost:8080
```

## Resources

| Resource | Endpoint |
|---|---|
| Films | `/films` |
| Individual film | `/films/{id}` |
| Genres | `/genres` |
| Individual genre | `/genres/{id}` |
| Screenings | `/screenings` |
| Individual screening | `/screenings/{id}` |

## HTTP Methods

| Method | Purpose |
|---|---|
| GET | Retrieve resources |
| POST | Create a resource |
| PUT | Update an existing resource |
| DELETE | Delete a resource |

## Expected HTTP Status Codes

| Status | Meaning |
|---|---|
| 200 OK | Request completed successfully |
| 201 Created | Resource created successfully |
| 204 No Content | Resource deleted successfully |
| 400 Bad Request | Invalid input or malformed JSON |
| 404 Not Found | Requested route or resource does not exist |
| 405 Method Not Allowed | HTTP method is not supported for the route |
| 409 Conflict | Request conflicts with existing data |
| 500 Internal Server Error | Unexpected server error |

## Error Response Format

Errors use a standard JSON envelope:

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

The `details` field contains additional validation information when available.

## Pagination

List endpoints are intended to support pagination.

| Parameter | Description | Default |
|---|---|---|
| `page` | Requested page number | 1 |
| `per_page` | Number of results per page | 20 |

Both parameters must be positive integers.

Example:

```text
GET /films?page=1&per_page=20
```

## Filtering

List endpoints may support resource-specific filtering.

The available filters and their exact query parameter names will be documented here once the resource handlers are finalized.

## Resource Operations

The API is designed to support create, retrieve, update, and delete operations for films, genres, and screenings.

Exact request fields, response examples, validation rules, and filter parameters will be finalized against the implemented handlers.

## Notes

- Request and response bodies use JSON.
- Database relationships are enforced using SQLite foreign keys.
- Deleting a film cascades to its associated screenings and film-genre relationships.
- Deleting a genre cascades to its associated film-genre relationships.
