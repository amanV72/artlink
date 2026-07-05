# ArtLink — Complete Project Analysis

## Overview

**ArtLink** is a **social media platform for artists**, built as a **microservices architecture** using **Spring Boot 4.x**, **Spring Cloud 2025.x**, and **Java 21**. It enables artists to create profiles, share media posts, follow each other, give "stars" (likes on profiles), search for users, engage in real-time messaging, and interact with posts via likes and comments.

---

## Architecture Diagram

```mermaid
graph TB
    subgraph Client
        FE["Frontend (React)"]
    end

    subgraph Infrastructure
        KC["Keycloak :8440"]
        EUR["Eureka Server :8761"]
        CFG["Config Server :8888"]
    end

    subgraph Gateway
        GW["API Gateway :8080"]
    end

    subgraph Services
        US["User Service :8081"]
        PS["Post Service :8082"]
        MS["Media Service :8083"]
        SS["Search Service :8084"]
        MSG["Message Service :8086"]
        LS["Like Service :8087"]
        CS["Comment Service :8088"]
    end

    subgraph Data Stores
        MYSQL["MySQL :3307"]
        MONGO["MongoDB :27018"]
        ES["Elasticsearch :9200"]
        REDIS["Redis :6379"]
    end

    subgraph Messaging
        ZK["Zookeeper :2181"]
        KF["Kafka :9092"]
        KUI["Kafka UI :8085"]
    end

    FE --> GW
    GW -->|JWT Validation| KC
    GW --> US
    GW --> PS
    GW --> MS
    GW --> SS
    GW --> LS
    GW --> CS
    GW -->|WebSocket| MSG

    US --> MYSQL
    US -->|Kafka Producer| KF
    MS --> MYSQL
    MSG --> MYSQL
    LS --> MYSQL
    PS --> MONGO
    CS --> MONGO
    
    SS -->|Kafka Consumer| KF
    MSG -->|REST Client| US
    LS -->|Kafka Producer| KF
    CS -->|Kafka Producer| KF
    PS -->|Kafka Consumer| KF

    EUR -.->|Service Discovery| GW
    EUR -.->|Service Discovery| US
    EUR -.->|Service Discovery| PS
    EUR -.->|Service Discovery| MS
    EUR -.->|Service Discovery| SS
    EUR -.->|Service Discovery| MSG
    EUR -.->|Service Discovery| LS
    EUR -.->|Service Discovery| CS

    CFG -.->|Config| GW
    CFG -.->|Config| US
    CFG -.->|Config| PS
    CFG -.->|Config| MS
    CFG -.->|Config| SS
    CFG -.->|Config| MSG
    CFG -.->|Config| LS
    CFG -.->|Config| CS

    KF --> ZK
    KUI --> KF
```

---

## Technology Stack

| Layer | Technology | Version |
|---|---|---|
| Language | Java | 21 |
| Framework | Spring Boot | 4.0.3 – 4.1.0 |
| Cloud | Spring Cloud | 2025.1.0 – 2025.1.2 |
| Service Discovery | Netflix Eureka | — |
| API Gateway | Spring Cloud Gateway (WebFlux) | — |
| Auth | Keycloak (OAuth2 / OIDC) | 26.4.7 |
| Relational DB | MySQL | latest |
| Document DB | MongoDB | latest |
| Search Engine | Elasticsearch | 9.2.0 |
| Message Broker | Apache Kafka (Confluent) | 7.6.1 |
| Cache | Redis | 8-alpine |
| Real-time | WebSocket (STOMP) | — |
| Build Tool | Gradle | — |
| Containerization | Docker Compose | — |

---

## Microservices Breakdown

### 1. Config Server (`:8888`)

- **Role**: Centralized configuration management using `native` profile
- **DB**: None

Serves configuration files for all services. Each microservice fetches its config at startup via `spring.config.import: configserver:http://localhost:8888`.

---

### 2. Eureka Server (`:8761`)

- **Role**: Service discovery and registration
- **Spring Boot**: 4.1.0

All business services register with Eureka. The gateway uses `lb://SERVICE-NAME` URIs for load-balanced routing.

---

### 3. API Gateway (`:8080`)

- **Spring Boot**: 4.1.0
- **Type**: Reactive (WebFlux)

**Key components:**
- Route definitions for all services + WebSocket route for `/ws`
- OAuth2 resource server, role-based access (`ROLE_USER`, `ROLE_ADMIN`)
- Extracts JWT `sub` claim → injects `X-User-ID` header downstream
- Circuit breaker fallback endpoints
- Request logging filter

**Route Mapping:**

| Route | Target Service |
|---|---|
| `/api/posts/**` | `POST-SERVICE` |
| `/api/media/**` | `MEDIA-SERVICE` |
| `/api/users/**`, `/api/admin/**` | `USER-SERVICE` |
| `/api/search/**` | `SEARCH-SERVICE` |
| `/api/likes/**` | `LIKE-SERVICE` |
| `/api/comments/**` | `COMMENT-SERVICE` |
| `/api/message/**` | `MESSAGE-SERVICE` |
| `/ws` | `MESSAGE-SERVICE` (WebSocket) |

**Security Rules:**
- `POST /api/users` → **permitAll** (registration)
- `/api/admin/**` → requires `ROLE_ADMIN`
- All other `/api/**` → requires `ROLE_USER`
- `/ws/**` → authenticated
- Roles extracted from Keycloak's `resource_access.oauth2-artlink-pkce.roles`

---

### 4. User Service (`:8081`)

- **Spring Boot**: 4.0.5
- **DB**: MySQL (`user` database)
- **Kafka**: Producer (`userAdded-out-0` → `user-added` topic)

**Data Model:**
- **User**: id, keycloakId, username, fullName, bio, profilePicture, email, portfolioUrl, isPrivateAccount, isVerified, isActive, stars, followersCount, followingCount, postsCount, userRole, createdAt, updatedAt
- **ArtCategory**: id, name
- **Skills**: id, skillName
- **Follow**: id, followerId, followingId
- **Stars**: id, giverId, receiverId

**API Endpoints:**

| Method | Path | Description |
|---|---|---|
| `POST` | `/api/users` | Register new user (also creates in Keycloak) |
| `GET` | `/api/users` | List all users |
| `GET` | `/api/users/{id}` | Get user by DB ID |
| `GET` | `/api/users/username/{username}` | Get user by username |
| `POST` | `/api/users/batch` | Get multiple users by Keycloak IDs |
| `PUT` | `/api/users/update` | Update current user (uses `X-User-ID` header) |
| `POST` | `/api/users/follow/{followingId}` | Follow a user |
| `DELETE` | `/api/users/unfollow/{followingId}` | Unfollow a user |
| `POST` | `/api/users/star/{receiverId}` | Give a star to a user |
| `DELETE` | `/api/users/star/{receiverId}` | Remove a star |
| `GET` | `/api/users/star/{receiverId}/status` | Check star status |

**Key Logic:**
- Creates users in Keycloak via Admin REST API, assigns `USER` client role
- On profile update, publishes `UserResponseEvent` to Kafka for search indexing
- Manages follow/unfollow with denormalized counter updates
- Star/unstar with counter management

---

### 5. Post Service (`:8082`)

- **Spring Boot**: 4.0.3
- **DB**: MongoDB (`postdb`)
- **Kafka**: Consumer (`post-like-events`, `post-comment-events`)

**Data Model (MongoDB Document):**
- id, userId (indexed), caption, tags, media (embedded: id, url, type), likeCount, commentCount, createdAt (indexed), updatedAt

**API Endpoints:**

| Method | Path | Description |
|---|---|---|
| `POST` | `/api/posts` | Create post (uses `X-User-ID`) |
| `GET` | `/api/posts/{postId}` | Get post by ID |
| `GET` | `/api/posts/user/{userId}` | Get user's posts |
| `GET` | `/api/posts/tag/{tag}` | Get posts by tag |
| `GET` | `/api/posts/feed` | Get feed (latest 10 posts) |

**Key Logic:**
- Listens to Kafka topics for like and comment events.
- Atomically updates `likeCount` and `commentCount` using MongoDB `$inc` operator.

---

### 6. Media Service (`:8083`)

- **Spring Boot**: 4.0.5
- **DB**: MySQL (`media` database)
- **Storage**: Local filesystem (`uploads/`)

**Key Logic:**
- Uploads files to `uploads/{image|video|audio|document|other}/{uuid_filename}`
- Stores metadata in MySQL (url, fileName, type, userId, size)
- Serves files via resource handler configurations
- Returns URLs hardcoded to `http://localhost:8083/media/...`

**Supported Media Types:** `IMAGE`, `VIDEO`, `AUDIO`, `DOCUMENT`, `OTHER`

---

### 7. Search Service (`:8084`)

- **Spring Boot**: 4.0.5
- **DB**: Elasticsearch
- **Kafka**: Consumer (`userAdded-in-0` ← `user-added` topic)

**Data Flow:**
```
User Service → (Kafka: user-added topic) → Search Service → Elasticsearch
```

**Elasticsearch Document:** Index: `users` with fields: id, username, fullName, bio, profilePicture, artCategory, skills, isVerified, followersCount, postsCount.

**API Endpoints:**

| Method | Path | Description |
|---|---|---|
| `GET` | `/api/search/suggestions?q=` | Autocomplete/typeahead search |
| `GET` | `/api/search/users?q=` | Full user search |

---

### 8. Message Service (`:8086`)

- **Spring Boot**: 4.1.0
- **DB**: MySQL (`message` database)
- **Protocol**: REST + WebSocket (STOMP)

**Data Model:**
- **Conversation**: id, type, name, directKey
- **ConversationMember**: id, conversationId, userId, joinedAt
- **Message**: id, conversationId, senderId, content, status, createdAt

**REST Endpoints:**

| Method | Path | Description |
|---|---|---|
| `POST` | `/api/message/send` | Send message (REST) |
| `GET` | `/api/message/{conversationId}/messages` | Get paginated messages |
| `GET` | `/api/message/conversations` | Get user's conversations |
| `GET` | `/api/message/conversations/{conversationId}` | Get conversation details |

**WebSocket Endpoints (STOMP):**

| Destination | Description |
|---|---|
| `/app/chat.send` | Send message via WS |
| `/app/chat.typing` | Typing indicator |
| `/topic/conversation/{id}` | Subscribe to conversation messages |
| `/topic/conversation/{id}/typing` | Subscribe to typing events |

**Inter-Service Communication:**
- Uses declarative RestClient HTTP interface to fetch user details (name, profile picture) from User Service via Eureka load balancing.

---

### 9. Like Service (`:8087`)

- **Spring Boot**: 4.1.0
- **DB**: MySQL (`like_db`)
- **Kafka**: Producer (`postLikeEvent-out-0` → `post-like-events` topic)

**Data Model:**
- **PostLike (JPA Entity)**: id, userId (indexed), postId (indexed), createdAt
- Enforces unique constraint on `(user_id, post_id)` to prevent duplicate likes.

**API Endpoints:**

| Method | Path | Description |
|---|---|---|
| `POST` | `/api/likes/{postId}` | Like a post |
| `DELETE` | `/api/likes/{postId}` | Unlike a post |
| `GET` | `/api/likes/{postId}/status` | Check if current user liked |
| `GET` | `/api/likes/{postId}/count` | Get total like count |
| `GET` | `/api/likes/{postId}/users` | Paginated users who liked |
| `GET` | `/api/likes/user` | Paginated posts liked by user |

**Key Logic:**
- Transactions for likes/unlikes.
- Publishes like/unlike events to Kafka for the Post Service to sync counters.

---

### 10. Comment Service (`:8088`)

- **Spring Boot**: 4.1.0
- **DB**: MongoDB (`commentdb`)
- **Kafka**: Producer (`postCommentEvent-out-0` → `post-comment-events` topic)

**Data Model (MongoDB Document):**
- **Comment**: id, postId (indexed), userId (indexed), content, parentId (indexed), replyCount, edited, createdAt, updatedAt
- Uses compound index on `postId` and `parentId`.

**API Endpoints:**

| Method | Path | Description |
|---|---|---|
| `POST` | `/api/comments/{postId}` | Add comment (optional `parentId` for replies) |
| `PUT` | `/api/comments/{commentId}` | Edit own comment |
| `DELETE` | `/api/comments/{commentId}` | Delete own comment (cascades to replies) |
| `GET` | `/api/comments/post/{postId}` | Top-level comments (newest first) |
| `GET` | `/api/comments/{parentId}/replies` | Replies (oldest first) |
| `GET` | `/api/comments/{commentId}` | Get single comment |
| `GET` | `/api/comments/count/{postId}` | Get comment count |

**Key Logic:**
- Supports threaded replies.
- Ownership checks on edit/delete.
- Cascade deletes (deleting a parent comment deletes its replies).
- Sends Kafka events with a delta for counter synchronization on Post Service.

---

## Inter-Service Communication Map

| From | To | Mechanism | Purpose |
|---|---|---|---|
| Gateway | All Services | HTTP (lb:// via Eureka) | Route requests |
| Gateway | Keycloak | HTTP | JWT validation |
| User Service | Search Service | Kafka (`user-added` topic) | Sync user profile to ES |
| Message Service | User Service | REST (`/api/users/batch`) | Fetch user names/avatars |
| Like Service | Post Service | Kafka (`post-like-events` topic) | Update like counts on posts |
| Comment Service | Post Service | Kafka (`post-comment-events` topic) | Update comment counts on posts |
| All Services | Config Server | HTTP | Fetch configuration |
| All Services | Eureka | HTTP | Service registration |

---

## Port Allocation

| Service | Port |
|---|---|
| API Gateway | 8080 |
| User Service | 8081 |
| Post Service | 8082 |
| Media Service | 8083 |
| Search Service | 8084 |
| Kafka UI | 8085 |
| Message Service | 8086 |
| Like Service | 8087 |
| Comment Service | 8088 |
| Keycloak | 8440 |
| Eureka | 8761 |
| Config Server | 8888 |
| MySQL | 3307 |
| MongoDB | 27018 |
| Elasticsearch | 9200 / 9300 |
| Kafka | 9092 |
| Zookeeper | 2181 |
| Redis | 6379 |
| Kibana | 5601 |

---

## Issues & Improvement Recommendations

### 🔴 Critical Issues

1. **Spring Boot version inconsistency** — Services use 4.0.3, 4.0.5, and 4.1.0 across different modules. Can cause subtle runtime incompatibilities.
2. **Spring Cloud version mismatch** — 2025.1.0, 2025.1.1, and 2025.1.2 used across services.
3. **Hardcoded media URL** — `http://localhost:8083/media/...` in `MediaService.java`. Breaks in non-localhost deployments.
4. **NullPointerException risk in `updateUser`** — Calls `artCategoryRepo.findById(userRequest.getCategoryId())` unconditionally even when `categoryId` might be null (it is already checked in helper methods but here it crashes).
5. **Keycloak client UUID hardcoded** in config server configs (`user-service.yml`).
6. **Config server search-location is an absolute Windows path** — Breaks portability (e.g. running in Docker or on another machine).

### 🟡 Moderate Issues

7. **No global exception handling** — Services throw generic `RuntimeException` without a unified `@ControllerAdvice` (Except Like & Comment Services).
8. **Leftover naming from previous project** — `group = 'com.ecommerce'` in User Service, and `cartServiceClient` in Message Service.
9. **`System.out.println` used for logging** instead of SLF4J logger configurations.
10. **Redis is in docker-compose but unused** — Dependency is commented out in gateway.
11. **Resilience4j configured but not active** — Circuit breaker dependency is commented out.
12. **Post feed is hardcoded to 10 items** with no pagination support.
13. **No input validation** — Missing `@Valid`, `@NotBlank`, etc., on request bodies (Except in Comment Service).
14. **Kafka event not sent on user registration** (commented out). Users are not searchable until profile update.
15. **`optional:` config import prefix inconsistent** — Post and Media services will crash if config server is down on boot.

---

## Summary Statistics

| Metric | Count |
|---|---|
| Microservices | 10 (8 business + 2 infra) |
| Docker containers | 9 (infra only) |
| Database schemas | 4 MySQL (`user`, `media`, `message`, `like_db`) + 2 MongoDB (`postdb`, `commentdb`) + 1 Elasticsearch (`users` index) |
| REST API endpoints | ~33 |
| Kafka topics | 3 (`user-added`, `post-like-events`, `post-comment-events`) |
| WebSocket channels | 2 patterns (`/topic/conversation/{id}`, `/topic/conversation/{id}/typing`) |
| Total Java source files | ~80+ |

---

## What's Working Well ✅

- **Clean microservices separation** — Each domain has its own service, database, and deployment configuration.
- **Centralized config** via Spring Cloud Config Server.
- **Keycloak integration** — Proper OAuth2/OIDC setup with PKCE and roles mapping.
- **Event-driven synchronization** — Decoupled communication via Kafka handles profile search indexing as well as updating likes/comments counts on posts.
- **Real-time messaging** — STOMP over WebSocket with active typing indicators.
- **User identity propagation** — Gateway extracts JWT subject and maps it as `X-User-ID` header.
- **Service discovery** — Eureka-based load balancing works seamlessly.
- **Robust Exception Handling & Validation** — Used effectively in Like and Comment services.
