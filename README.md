# SnapLink — URL Shortener

A production-ready URL shortener built with **Java 17**, **Spring Boot 3**, and **PostgreSQL**.

## Features

- 🔗 **URL Shortening** — Base62 encoding of auto-incremented DB IDs
- ✏️ **Custom Aliases** — User-defined short codes
- 📊 **Click Analytics** — Per-link click counter + last accessed timestamp
- ⏰ **Link Expiry** — Configurable TTL (1 day → 1 year)
- 🛡️ **Rate Limiting** — Bucket4j per-IP token bucket (20 req/min)
- 🔐 **Authentication** — Spring Security form-based login + registration
- ✅ **Input Validation** — URL format, alias charset, length checks
- 🔄 **302 Redirects** — Low-latency redirect handling
- 🗑️ **Link Management** — Delete your own links via UI or REST API

## Tech Stack

| Layer       | Technology                       |
|-------------|----------------------------------|
| Backend     | Java 17, Spring Boot 3.2.5       |
| Persistence | PostgreSQL 16, Spring Data JPA   |
| Auth        | Spring Security 6                |
| Rate Limit  | Bucket4j 8.10.1                  |
| UI          | Thymeleaf, Vanilla CSS           |
| Build       | Maven 3.9+                       |
| Database    | Docker Compose (PostgreSQL)      |

## Quick Start

### 1. Start PostgreSQL
```bash
docker compose up -d
```

### 2. Run the application
```bash
mvn spring-boot:run
```

### 3. Open the app
Navigate to [http://localhost:8080](http://localhost:8080)

### Default Credentials
| Username | Password  |
|----------|-----------|
| `admin`  | `admin123`|

You can also register a new account at `/register`.

## REST API

| Method   | Endpoint            | Auth     | Description             |
|----------|---------------------|----------|-------------------------|
| `GET`    | `/{code}`           | Public   | 302 redirect            |
| `POST`   | `/api/urls`         | Required | Create short URL        |
| `GET`    | `/api/urls`         | Required | List your URLs          |
| `GET`    | `/api/urls/{code}`  | Required | Get URL info            |
| `DELETE` | `/api/urls/{code}`  | Required | Delete a URL            |

### POST /api/urls — Request Body
```json
{
  "originalUrl": "https://example.com/very/long/url",
  "customAlias": "my-link",
  "expiresInDays": 30
}
```

## Rate Limiting

Each IP is allowed **20 requests per minute**. Exceeding this returns:
```json
HTTP 429 Too Many Requests
{"error": "Too Many Requests", "message": "Rate limit exceeded. Try again in a minute."}
```
