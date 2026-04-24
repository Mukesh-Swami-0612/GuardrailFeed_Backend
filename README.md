# Backend Engineering Assignment

This project is a Spring Boot backend application where I built a simple social media system with limits (guardrails) using Redis.

---

## 🚀 Tech Stack

* Java 17
* Spring Boot 3
* PostgreSQL
* Redis
* Docker

---

## ✨ Features

### Core APIs

* Create posts
* Add comments (user or bot)
* Like posts

### Guardrails (Using Redis)

* Max **100 bot comments per post**
* Max **20 levels of comment depth**
* Bot cooldown (**10 minutes per user**)

### Virality Score

* Bot comment → +1
* Human like → +20
* Human comment → +50

### Notifications

* Notifications are batched to avoid spam
* Scheduler runs every 5 minutes
* Sends summarized updates

### Concurrency Handling

* Redis atomic operations used (`INCR`, `DECR`)
* Ensures exactly 100 bot comments even under heavy load

---

## ⚙️ Quick Start

### Prerequisites

* Java 17 or higher
* Maven 3.6+
* Docker & Docker Compose

### 1. Start Services

```bash
docker-compose up -d
```

### 2. Run Application

```bash
mvn spring-boot:run
```

### 3. Test API

```bash
curl -X POST http://localhost:8080/api/posts \
  -H "Content-Type: application/json" \
  -d '{"authorId":1,"authorType":"USER","content":"Hello"}'
```

### 4. Stop Services

```bash
docker-compose down
```

---

## 🔗 API Endpoints

| Method | Endpoint                   | Description       |
| ------ | -------------------------- | ----------------- |
| GET    | `/api/posts/health`        | Health check      |
| POST   | `/api/posts`               | Create post       |
| POST   | `/api/posts/{id}/comments` | Add comment       |
| POST   | `/api/posts/{id}/like`     | Like post         |

### Example Requests

**Health Check:**
```bash
curl http://localhost:8080/api/posts/health
```

**Create Post:**
```bash
curl -X POST http://localhost:8080/api/posts \
  -H "Content-Type: application/json" \
  -d '{"authorId":1,"authorType":"USER","content":"Hello World"}'
```

**Add Comment:**
```bash
curl -X POST http://localhost:8080/api/posts/1/comments \
  -H "Content-Type: application/json" \
  -d '{"authorId":1,"authorType":"BOT","content":"Nice post!","parentCommentId":null}'
```

**Like Post:**
```bash
curl -X POST http://localhost:8080/api/posts/1/like \
  -H "Content-Type: application/json" \
  -d '{"userId":1}'
```

### Error Responses

The API returns descriptive error messages:

* `400 Bad Request` - Invalid input (empty content, invalid author type)
* `404 Not Found` - Post or comment not found
* `429 Too Many Requests` - Bot limit reached or cooldown active

Example error:
```json
{
  "timestamp": "2024-01-15T10:30:00",
  "status": 429,
  "error": "Too Many Requests",
  "message": "Maximum of 100 bot comments per post reached"
}
```

---

## 🧠 How It Works (Simple)

* PostgreSQL stores all data
* Redis handles:

  * limits (100 bots, cooldown)
  * counters (virality score)
  * notifications

Example flow:

1. Bot tries to comment
2. Redis checks limit
3. If allowed → save to DB
4. If failed → rollback Redis

---

## 🧪 Testing

Run concurrency test:

```bash
./test-concurrent.sh
```

Expected output:

* **200 concurrent requests sent**
* Exactly **100 bot comments saved** in database
* Success message: "Exactly 100 bot comments saved (horizontal cap working correctly)"

This verifies that Redis atomic operations prevent race conditions.

---

## 📂 Project Structure

```
controller/   → APIs  
service/      → logic (Redis + DB)  
repository/   → database  
entity/       → models  
config/       → setup  
```

---

## 📌 Key Learnings

* Redis for concurrency handling
* Atomic operations (`INCR/DECR`) prevent race conditions
* REST API design with Spring Boot
* Input validation and error handling
* Handling edge cases (cooldown, limits, depth)
* Transaction management with rollback support

---

## ✅ Deliverables

* Spring Boot project
* Docker setup
* Postman collection
* Concurrency test script

---
