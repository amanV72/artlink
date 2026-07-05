# Feed Service & Recommendation Engine — Full Implementation Plan

## 1. Overview

A new **Feed Service** (port `8089`) that provides:
1. **Personalized Feed** — Posts from users you follow, ranked by recency + engagement
2. **Explore/Discover Feed** — Recommended posts from users you don't follow, based on your interests
3. **Trending Feed** — Posts with the highest engagement velocity in a time window

The service uses **Redis** (already in docker-compose but unused) for feed caching and interest profiles, **MongoDB** for user interaction history, and **Kafka** for real-time event consumption.

---

## 2. Architecture

```mermaid
graph TB
    subgraph "Feed Service :8089"
        FC["Feed Controller"]
        FS["Feed Service"]
        RE["Recommendation Engine"]
        RC["Redis Cache"]
    end

    subgraph "Kafka Topics (consumed)"
        T1["post-events"]
        T2["post-like-events"]
        T3["follow-events (NEW)"]
    end

    subgraph "Existing Services"
        US["User Service :8081"]
        PS["Post Service :8082"]
    end

    subgraph "Data Stores"
        REDIS["Redis :6379"]
        MONGO["MongoDB :27018"]
    end

    GW["Gateway :8080"] --> FC
    FC --> FS
    FC --> RE
    FS --> RC
    RE --> RC
    RC --> REDIS
    FS --> MONGO
    RE --> MONGO

    T1 --> FS
    T2 --> RE
    T3 --> FS

    FS -->|REST via Eureka| US
    FS -->|REST via Eureka| PS
```

---

## 3. Feed Generation Strategy

### 3.1 Following Feed (Fan-out on Write + Read)

**On new post creation** (consumed from `post-events` topic):
1. Look up the post author's followers from the local follow graph (materialized from `follow-events`)
2. For each follower, push the `postId` into their Redis sorted set: `feed:following:{userId}`
3. Score = post timestamp (epoch millis) → naturally sorted by recency
4. Trim each feed to the latest 500 entries

**On feed request** (`GET /api/feed/following`):
1. Read from `feed:following:{userId}` sorted set (paginated via ZREVRANGE)
2. Batch-fetch post details from Post Service (via REST, with local cache)
3. Return hydrated feed

### 3.2 Explore Feed (Recommendation Engine)

**Build a user interest profile** from their interactions:
- When a user likes a post → fetch the post's `tags` and `artCategory`
- Increment scores in `interests:{userId}` Redis hash: `{tag1: +1, tag2: +1}`
- Decay scores periodically (multiply by 0.9 daily) to keep interests fresh

**On explore feed request** (`GET /api/feed/explore`):
1. Read the user's top 10 interest tags from `interests:{userId}`
2. Query Elasticsearch (`posts` index) for posts matching those tags, excluding:
   - Posts by users the requester already follows
   - Posts the user has already interacted with
3. Boost posts with higher engagement scores (likeCount + commentCount × 2)
4. Return paginated results

### 3.3 Trending Feed

**Maintain a sliding-window engagement scoreboard:**
- Every like/comment event increments a score in `trending:posts` Redis sorted set
- Score = weighted engagement: `likes × 1 + comments × 2`
- Use Redis TTL or a scheduled task to reset/decay every 24 hours

**On trending feed request** (`GET /api/feed/trending`):
1. Read top N from `trending:posts` sorted set
2. Batch-fetch post details from Post Service
3. Return paginated results

---

## 4. Data Models

### 4.1 MongoDB Collections (database: `feeddb`)

#### `follow_graph` — Materialized follow relationships
```java
@Document(collection = "follow_graph")
@CompoundIndex(name = "idx_follower", def = "{'followerId': 1}")
@CompoundIndex(name = "idx_following", def = "{'followingId': 1}")
public class FollowRelation {
    @Id
    private String id;

    @Indexed
    private String followerId;    // Keycloak ID of the follower

    @Indexed
    private String followingId;   // Keycloak ID of the user being followed

    private Instant createdAt;
}
```

#### `user_interactions` — Interaction history for recommendations
```java
@Document(collection = "user_interactions")
@CompoundIndex(name = "idx_user_action", def = "{'userId': 1, 'action': 1}")
public class UserInteraction {
    @Id
    private String id;

    @Indexed
    private String userId;

    private String postId;

    private String action;         // LIKED, COMMENTED, VIEWED

    private List<String> postTags; // Copied from the post for fast access

    private Instant timestamp;
}
```

### 4.2 Redis Keys

| Key Pattern | Type | Purpose | TTL |
|---|---|---|---|
| `feed:following:{userId}` | Sorted Set | Personalized feed (postIds scored by timestamp) | 48h |
| `interests:{userId}` | Hash | User interest profile (`tag → score`) | 7 days |
| `trending:posts` | Sorted Set | Global trending posts (`postId → engagement score`) | 24h |
| `post:cache:{postId}` | Hash | Cached post data for fast hydration | 1h |
| `followers:{userId}` | Set | Cached follower list for fan-out | 6h |

---

## 5. Kafka Events

### 5.1 Events Consumed

| Topic | Source | Purpose in Feed Service |
|---|---|---|
| `post-events` | Post Service | Fan-out new posts to followers' feeds + cache post data |
| `post-like-events` | Like Service | Update trending scores + user interest profiles |
| `post-comment-events` | Comment Service | Update trending scores |
| `follow-events` (**NEW**) | User Service | Update local follow graph + precompute follower lists |

### 5.2 New Topic: `follow-events`

Currently, the User Service's `FollowService` does not publish Kafka events. You need to add this.

**Event DTO:**
```java
public class FollowEvent {
    private String followerId;
    private String followingId;
    private String action; // FOLLOWED or UNFOLLOWED
}
```

---

## 6. REST API Endpoints

### Feed Controller (`/api/feed`)

| Method | Endpoint | Description |
|---|---|---|
| `GET` | `/api/feed/following?page=0&size=20` | Posts from followed users (newest first) |
| `GET` | `/api/feed/explore?page=0&size=20` | Recommended posts based on interests |
| `GET` | `/api/feed/trending?page=0&size=20` | Trending posts (highest engagement) |

### Response DTO
```java
public class FeedPostResponse {
    private String postId;
    private String userId;
    private String caption;
    private List<String> tags;
    private List<MediaDto> media;   // Hydrated from Post Service
    private long likeCount;
    private long commentCount;
    private Instant createdAt;
}
```

---

## 7. Inter-Service Communication

The Feed Service needs to call Post Service and User Service to hydrate feed data.

### 7.1 Post Service Client (REST via Eureka)

```java
@HttpExchange
public interface PostServiceClient {

    @GetExchange("/api/posts/{postId}")
    PostResponse getPostById(@PathVariable String postId);

    @PostExchange("/api/posts/batch")  // You'll need to add this endpoint to Post Service
    List<PostResponse> getPostsByIds(@RequestBody List<String> postIds);
}
```

> **Note**: Post Service currently has no batch endpoint. You need to add:
> - `POST /api/posts/batch` — accepts a list of postIds, returns list of PostResponseDto

### 7.2 User Service Client (REST via Eureka)

```java
@HttpExchange
public interface UserServiceClient {

    @GetExchange("/api/users/followers/{userId}")  // You'll need to add this endpoint
    List<String> getFollowerIds(@PathVariable String userId);
}
```

> **Note**: User Service FollowRepo currently has no `findByFollowingId` query. You need to add:
> - A repository method: `List<Follow> findByFollowingId(String followingId)`
> - An endpoint: `GET /api/users/followers/{userId}` returning follower Keycloak IDs

---

## 8. File Structure

```
feed/
├── build.gradle
├── settings.gradle
├── .env
├── src/main/resources/
│   └── application.yml
└── src/main/java/com/artlink/feed/
    ├── FeedApplication.java
    ├── controllers/
    │   └── FeedController.java
    ├── services/
    │   ├── FeedService.java              // Following feed logic
    │   ├── RecommendationService.java    // Explore feed + interest profiles
    │   └── TrendingService.java          // Trending feed logic
    ├── models/
    │   ├── FollowRelation.java           // MongoDB document
    │   └── UserInteraction.java          // MongoDB document
    ├── repositories/
    │   ├── FollowRelationRepo.java       // MongoDB repository
    │   └── UserInteractionRepo.java      // MongoDB repository
    ├── dto/
    │   ├── FeedPostResponse.java         // Feed item response
    │   └── MediaDto.java                 // Media sub-object
    ├── kafka/
    │   ├── FeedEventConsumer.java         // Consumers for all 4 topics
    │   └── dto/
    │       ├── PostResponseEvent.java
    │       ├── PostLikeEvent.java
    │       ├── PostCommentEvent.java
    │       └── FollowEvent.java
    ├── client/
    │   ├── PostServiceClient.java        // Declarative HTTP interface
    │   ├── PostServiceClientConfig.java
    │   └── RestClientConfig.java         // Load-balanced RestClient
    ├── config/
    │   └── RedisConfig.java              // RedisTemplate bean config
    └── exceptions/
        └── GlobalExceptionHandler.java
```

**Total new files: ~22**

---

## 9. Detailed Implementation Guide

### 9.1 `build.gradle`

```gradle
plugins {
    id 'java'
    id 'org.springframework.boot' version '4.1.0'
    id 'io.spring.dependency-management' version '1.1.7'
}

group = 'com.artlink'
version = '0.0.1-SNAPSHOT'

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}

configurations {
    compileOnly {
        extendsFrom annotationProcessor
    }
}

repositories {
    mavenCentral()
}

ext {
    set('springCloudVersion', "2025.1.2")
}

dependencies {
    implementation 'org.springframework.cloud:spring-cloud-starter-netflix-eureka-client'
    implementation 'org.springframework.cloud:spring-cloud-stream-binder-kafka'
    implementation 'org.springframework.boot:spring-boot-starter-actuator'
    implementation 'org.springframework.boot:spring-boot-starter-data-mongodb'
    implementation 'org.springframework.boot:spring-boot-starter-data-redis'
    implementation 'org.springframework.boot:spring-boot-starter-webmvc'
    implementation 'org.springframework.cloud:spring-cloud-starter-config'
    compileOnly 'org.projectlombok:lombok'
    annotationProcessor 'org.projectlombok:lombok'
    testImplementation 'org.springframework.boot:spring-boot-starter-test'
    testRuntimeOnly 'org.junit.platform:junit-platform-launcher'
}

dependencyManagement {
    imports {
        mavenBom "org.springframework.cloud:spring-cloud-dependencies:${springCloudVersion}"
    }
}

tasks.named('test') {
    useJUnitPlatform()
}
```

### 9.2 `FeedApplication.java`

```java
@SpringBootApplication
@EnableMongoAuditing
public class FeedApplication {
    public static void main(String[] args) {
        SpringApplication.run(FeedApplication.class, args);
    }
}
```

### 9.3 `FeedEventConsumer.java` (All 4 Kafka consumers)

```java
@Slf4j
@Component
@RequiredArgsConstructor
public class FeedEventConsumer {

    private final FeedService feedService;
    private final RecommendationService recommendationService;
    private final TrendingService trendingService;

    // --- New posts: fan-out to followers' feeds ---
    @Bean
    public Consumer<PostResponseEvent> postEvent() {
        return event -> {
            log.info("New post event: postId={}, userId={}", event.getId(), event.getUserId());
            feedService.fanOutPost(event);
            feedService.cachePostData(event);
        };
    }

    // --- Likes: update trending + user interests ---
    @Bean
    public Consumer<PostLikeEvent> feedLikeEvent() {
        return event -> {
            log.info("Like event for feed: postId={}, action={}", event.getPostId(), event.getAction());
            if ("LIKED".equals(event.getAction())) {
                trendingService.incrementEngagement(event.getPostId(), 1);
                // Note: userId isn't in the like event currently.
                // See Section 10 for the modification needed.
            } else {
                trendingService.decrementEngagement(event.getPostId(), 1);
            }
        };
    }

    // --- Comments: update trending ---
    @Bean
    public Consumer<PostCommentEvent> feedCommentEvent() {
        return event -> {
            log.info("Comment event for feed: postId={}, delta={}", event.getPostId(), event.getDelta());
            trendingService.incrementEngagement(event.getPostId(), event.getDelta() * 2); // comments weighted 2x
        };
    }

    // --- Follows: update local follow graph ---
    @Bean
    public Consumer<FollowEvent> followEvent() {
        return event -> {
            log.info("Follow event: {} -> {} ({})", event.getFollowerId(), event.getFollowingId(), event.getAction());
            if ("FOLLOWED".equals(event.getAction())) {
                feedService.handleFollow(event.getFollowerId(), event.getFollowingId());
            } else {
                feedService.handleUnfollow(event.getFollowerId(), event.getFollowingId());
            }
        };
    }
}
```

### 9.4 `FeedService.java` (Following Feed)

```java
@Slf4j
@Service
@RequiredArgsConstructor
public class FeedService {

    private final FollowRelationRepo followRelationRepo;
    private final StringRedisTemplate redisTemplate;
    // Use RestClient-based PostServiceClient to hydrate post data

    private static final String FEED_KEY_PREFIX = "feed:following:";
    private static final String POST_CACHE_PREFIX = "post:cache:";
    private static final String FOLLOWERS_KEY_PREFIX = "followers:";
    private static final int MAX_FEED_SIZE = 500;

    /**
     * Fan-out a new post to all followers' feeds in Redis.
     */
    public void fanOutPost(PostResponseEvent event) {
        String authorId = event.getUserId();
        Set<String> followerIds = getFollowerIds(authorId);

        double score = event.getCreatedAt().toEpochMilli();

        for (String followerId : followerIds) {
            String feedKey = FEED_KEY_PREFIX + followerId;
            redisTemplate.opsForZSet().add(feedKey, event.getId(), score);

            // Trim to MAX_FEED_SIZE entries
            Long size = redisTemplate.opsForZSet().size(feedKey);
            if (size != null && size > MAX_FEED_SIZE) {
                redisTemplate.opsForZSet().removeRange(feedKey, 0, size - MAX_FEED_SIZE - 1);
            }

            // Set TTL if newly created
            redisTemplate.expire(feedKey, Duration.ofHours(48));
        }

        log.info("Fanned out post {} to {} followers", event.getId(), followerIds.size());
    }

    /**
     * Get following feed for a user (paginated).
     */
    public List<FeedPostResponse> getFollowingFeed(String userId, int page, int size) {
        String feedKey = FEED_KEY_PREFIX + userId;
        long start = (long) page * size;
        long end = start + size - 1;

        // Get postIds sorted by score descending (newest first)
        Set<String> postIds = redisTemplate.opsForZSet().reverseRange(feedKey, start, end);

        if (postIds == null || postIds.isEmpty()) {
            // Cold start: build feed from follow graph + Post Service
            return buildColdStartFeed(userId, page, size);
        }

        // Hydrate post data (from cache or Post Service)
        return hydratePostIds(new ArrayList<>(postIds));
    }

    /**
     * Cold start: when Redis feed is empty, query Post Service directly.
     * Fetch followed user IDs → batch-fetch their recent posts.
     */
    private List<FeedPostResponse> buildColdStartFeed(String userId, int page, int size) {
        List<String> followingIds = followRelationRepo.findByFollowerId(userId)
                .stream().map(FollowRelation::getFollowingId).toList();

        if (followingIds.isEmpty()) return List.of();

        // Call Post Service to get recent posts by these user IDs
        // (requires a new batch endpoint on Post Service — see Section 10)
        // Then cache them in Redis for subsequent requests
        return List.of(); // Implement with PostServiceClient
    }

    /**
     * Hydrate a list of postIds into full FeedPostResponse objects.
     * First check Redis cache, then fall back to Post Service REST call.
     */
    private List<FeedPostResponse> hydratePostIds(List<String> postIds) {
        List<FeedPostResponse> results = new ArrayList<>();

        for (String postId : postIds) {
            // Try Redis cache first
            Map<Object, Object> cached = redisTemplate.opsForHash().entries(POST_CACHE_PREFIX + postId);
            if (!cached.isEmpty()) {
                results.add(mapCacheToResponse(postId, cached));
            } else {
                // Fall back to Post Service REST call
                // PostServiceClient.getPostById(postId)
                // Then cache the result
            }
        }

        return results;
    }

    /**
     * Cache post data in Redis for fast hydration.
     */
    public void cachePostData(PostResponseEvent event) {
        String key = POST_CACHE_PREFIX + event.getId();
        Map<String, String> postData = Map.of(
                "userId", event.getUserId(),
                "caption", event.getCaption() != null ? event.getCaption() : "",
                "tags", event.getTags() != null ? String.join(",", event.getTags()) : "",
                "likeCount", String.valueOf(event.getLikeCount()),
                "commentCount", String.valueOf(event.getCommentCount()),
                "createdAt", event.getCreatedAt().toString()
        );
        redisTemplate.opsForHash().putAll(key, postData);
        redisTemplate.expire(key, Duration.ofHours(1));
    }

    /**
     * Handle follow event: update MongoDB graph + invalidate Redis.
     */
    public void handleFollow(String followerId, String followingId) {
        if (!followRelationRepo.existsByFollowerIdAndFollowingId(followerId, followingId)) {
            FollowRelation relation = new FollowRelation();
            relation.setFollowerId(followerId);
            relation.setFollowingId(followingId);
            relation.setCreatedAt(Instant.now());
            followRelationRepo.save(relation);
        }
        // Invalidate cached follower list
        redisTemplate.delete(FOLLOWERS_KEY_PREFIX + followingId);
    }

    /**
     * Handle unfollow event: update MongoDB graph + clean up feed.
     */
    public void handleUnfollow(String followerId, String followingId) {
        followRelationRepo.deleteByFollowerIdAndFollowingId(followerId, followingId);
        // Invalidate cached follower list
        redisTemplate.delete(FOLLOWERS_KEY_PREFIX + followingId);
        // Optionally: remove unfollowed user's posts from the follower's feed
    }

    private Set<String> getFollowerIds(String userId) {
        String key = FOLLOWERS_KEY_PREFIX + userId;
        Set<String> cached = redisTemplate.opsForSet().members(key);
        if (cached != null && !cached.isEmpty()) {
            return cached;
        }
        // Load from MongoDB
        List<FollowRelation> relations = followRelationRepo.findByFollowingId(userId);
        Set<String> followerIds = relations.stream()
                .map(FollowRelation::getFollowerId)
                .collect(Collectors.toSet());

        if (!followerIds.isEmpty()) {
            redisTemplate.opsForSet().add(key, followerIds.toArray(new String[0]));
            redisTemplate.expire(key, Duration.ofHours(6));
        }
        return followerIds;
    }
}
```

### 9.5 `RecommendationService.java` (Explore Feed)

```java
@Slf4j
@Service
@RequiredArgsConstructor
public class RecommendationService {

    private final UserInteractionRepo interactionRepo;
    private final FollowRelationRepo followRelationRepo;
    private final StringRedisTemplate redisTemplate;
    // Also needs ElasticsearchOperations or a SearchServiceClient

    private static final String INTERESTS_KEY_PREFIX = "interests:";

    /**
     * Record a user interaction and update interest profile.
     */
    public void recordInteraction(String userId, String postId, String action, List<String> postTags) {
        // Save interaction to MongoDB
        UserInteraction interaction = new UserInteraction();
        interaction.setUserId(userId);
        interaction.setPostId(postId);
        interaction.setAction(action);
        interaction.setPostTags(postTags);
        interaction.setTimestamp(Instant.now());
        interactionRepo.save(interaction);

        // Update interest profile in Redis
        if (postTags != null) {
            String key = INTERESTS_KEY_PREFIX + userId;
            for (String tag : postTags) {
                redisTemplate.opsForHash().increment(key, tag.toLowerCase(), 1);
            }
            redisTemplate.expire(key, Duration.ofDays(7));
        }
    }

    /**
     * Get explore/discover feed based on user interests.
     */
    public List<FeedPostResponse> getExploreFeed(String userId, int page, int size) {
        // 1. Get user's top interest tags
        List<String> topTags = getTopInterestTags(userId, 10);

        if (topTags.isEmpty()) {
            // Cold start: return globally popular posts
            return getGloballyPopularPosts(page, size);
        }

        // 2. Get IDs of users the requester follows (to exclude their posts)
        Set<String> followingIds = followRelationRepo.findByFollowerId(userId)
                .stream().map(FollowRelation::getFollowingId)
                .collect(Collectors.toSet());

        // 3. Query Elasticsearch for posts matching interest tags,
        //    excluding posts from followed users
        //    Use NativeQuery with:
        //    - must: multiMatch on "tags" field with topTags
        //    - must_not: terms filter on "userId" field with followingIds
        //    - Sort by: _score * (likeCount + commentCount * 2) — custom scoring

        // 4. Hydrate and return
        return List.of(); // Implement with ElasticsearchOperations or SearchServiceClient
    }

    /**
     * Get the user's top N interest tags from Redis.
     */
    private List<String> getTopInterestTags(String userId, int n) {
        String key = INTERESTS_KEY_PREFIX + userId;
        Map<Object, Object> interests = redisTemplate.opsForHash().entries(key);

        return interests.entrySet().stream()
                .sorted((a, b) -> {
                    long scoreA = Long.parseLong(a.getValue().toString());
                    long scoreB = Long.parseLong(b.getValue().toString());
                    return Long.compare(scoreB, scoreA); // Descending
                })
                .limit(n)
                .map(e -> e.getKey().toString())
                .toList();
    }

    /**
     * Fallback for new users: return globally popular posts.
     */
    private List<FeedPostResponse> getGloballyPopularPosts(int page, int size) {
        // Query Elasticsearch sorted by (likeCount + commentCount) descending
        return List.of(); // Implement
    }
}
```

### 9.6 `TrendingService.java`

```java
@Slf4j
@Service
@RequiredArgsConstructor
public class TrendingService {

    private final StringRedisTemplate redisTemplate;

    private static final String TRENDING_KEY = "trending:posts";
    private static final int MAX_TRENDING_SIZE = 200;

    public void incrementEngagement(String postId, int weight) {
        redisTemplate.opsForZSet().incrementScore(TRENDING_KEY, postId, weight);
        // Ensure TTL is set
        if (Boolean.FALSE.equals(redisTemplate.hasKey(TRENDING_KEY))) {
            redisTemplate.expire(TRENDING_KEY, Duration.ofHours(24));
        }
    }

    public void decrementEngagement(String postId, int weight) {
        redisTemplate.opsForZSet().incrementScore(TRENDING_KEY, postId, -weight);
    }

    public List<String> getTrendingPostIds(int page, int size) {
        long start = (long) page * size;
        long end = start + size - 1;
        Set<String> postIds = redisTemplate.opsForZSet().reverseRange(TRENDING_KEY, start, end);
        return postIds != null ? new ArrayList<>(postIds) : List.of();
    }
}
```

### 9.7 `FeedController.java`

```java
@Slf4j
@RestController
@RequestMapping("/api/feed")
@RequiredArgsConstructor
public class FeedController {

    private final FeedService feedService;
    private final RecommendationService recommendationService;
    private final TrendingService trendingService;

    @GetMapping("/following")
    public ResponseEntity<List<FeedPostResponse>> getFollowingFeed(
            @RequestHeader("X-User-ID") String userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(feedService.getFollowingFeed(userId, page, size));
    }

    @GetMapping("/explore")
    public ResponseEntity<List<FeedPostResponse>> getExploreFeed(
            @RequestHeader("X-User-ID") String userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(recommendationService.getExploreFeed(userId, page, size));
    }

    @GetMapping("/trending")
    public ResponseEntity<List<FeedPostResponse>> getTrendingFeed(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        List<String> postIds = trendingService.getTrendingPostIds(page, size);
        return ResponseEntity.ok(feedService.hydratePostIds(postIds));
    }
}
```

### 9.8 `RedisConfig.java`

```java
@Configuration
public class RedisConfig {

    @Bean
    public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory factory) {
        RedisTemplate<String, Object> template = new RedisTemplate<>();
        template.setConnectionFactory(factory);
        template.setKeySerializer(new StringRedisSerializer());
        template.setValueSerializer(new GenericJackson2JsonRedisSerializer());
        template.setHashKeySerializer(new StringRedisSerializer());
        template.setHashValueSerializer(new StringRedisSerializer());
        return template;
    }
}
```

### 9.9 `RestClientConfig.java` + `PostServiceClient.java`

Follow the same pattern as Message Service's client:

```java
// RestClientConfig.java
@Configuration
public class RestClientConfig {
    @Bean
    @Primary
    public RestClient.Builder plainRestClientBuilder() {
        return RestClient.builder();
    }

    @Bean
    @LoadBalanced
    public RestClient.Builder loadBalancedRestClientBuilder() {
        return RestClient.builder();
    }
}

// PostServiceClient.java
@HttpExchange
public interface PostServiceClient {
    @GetExchange("/api/posts/{postId}")
    FeedPostResponse getPostById(@PathVariable String postId);
}

// PostServiceClientConfig.java
@Configuration
public class PostServiceClientConfig {
    @Bean
    public PostServiceClient postServiceClient(
            @Qualifier("loadBalancedRestClientBuilder") RestClient.Builder builder) {
        RestClient client = builder.baseUrl("http://POST-SERVICE").build();
        HttpServiceProxyFactory factory = HttpServiceProxyFactory
                .builderFor(RestClientAdapter.create(client)).build();
        return factory.createClient(PostServiceClient.class);
    }
}
```

---

## 10. Modifications to Existing Services

### 10.1 User Service — Publish `follow-events`

#### Add `FollowEvent` DTO
```
user/src/main/java/com/artlink/user/dto/events/FollowEvent.java
```
```java
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FollowEvent {
    private String followerId;
    private String followingId;
    private String action; // FOLLOWED or UNFOLLOWED
}
```

#### Modify `FollowService.java`
Inject `StreamBridge` and publish events after follow/unfollow:
```java
// After followRepo.save(follow):
streamBridge.send("followEvent-out-0", new FollowEvent(followerId, followingId, "FOLLOWED"));

// After followRepo.deleteByFollowerIdAndFollowingId:
streamBridge.send("followEvent-out-0", new FollowEvent(followerId, followingId, "UNFOLLOWED"));
```

#### Modify `user-service.yml`
Add follow event producer binding:
```yaml
spring:
  cloud:
    stream:
      bindings:
        userAdded-out-0:
          destination: user-added
          content-type: application/json
        followEvent-out-0:             # NEW
          destination: follow-events
          content-type: application/json
```

---

### 10.2 Post Service — Add batch endpoint

#### Add to `PostController.java`
```java
@PostMapping("/batch")
public ResponseEntity<List<PostResponseDto>> getPostsByIds(@RequestBody List<String> postIds) {
    return ResponseEntity.ok(postService.getPostsByIds(postIds));
}
```

#### Add to `PostService.java`
```java
public List<PostResponseDto> getPostsByIds(List<String> postIds) {
    List<Post> posts = postRepo.findAllById(postIds);
    return posts.stream().map(this::mapToPostResponse).toList();
}
```

---

### 10.3 Like Service — Add `userId` to `PostLikeEvent`

The current `PostLikeEvent` only has `postId` and `action`. For the recommendation engine to know *who* liked *what*, add `userId`:

```java
public class PostLikeEvent {
    private String postId;
    private String userId;  // ADD THIS
    private String action;
}
```

Update `LikeService.java` to include userId when sending:
```java
streamBridge.send("postLikeEvent-out-0", new PostLikeEvent(postId, userId, "LIKED"));
```

Also update the matching DTO in Post Service's `kafka/dto/PostLikeEvent.java`.

---

### 10.4 Gateway — Add route for Feed Service

#### Modify `GatewayConfig.java`
```java
.route("feed-service", r -> r
        .path("/api/feed/**")
        .uri("lb://FEED-SERVICE")
)
```

#### Modify `SecurityConfig.java`
```java
.pathMatchers("/api/feed/**").hasRole("USER")
```

---

### 10.5 Config Server — New config file

#### `configurations/feed-service.yml`
```yaml
server:
  port: 8089

spring:
  data:
    mongodb:
      host: localhost
      port: 27018
      database: feeddb
      username: ${MONGO_USER}
      password: ${MONGO_PASS}
      authentication-database: admin
    redis:
      host: localhost
      port: 6379
  cloud:
    function:
      definition: postEvent;feedLikeEvent;feedCommentEvent;followEvent
    stream:
      bindings:
        postEvent-in-0:
          destination: post-events
          content-type: application/json
        feedLikeEvent-in-0:
          destination: post-like-events
          content-type: application/json
        feedCommentEvent-in-0:
          destination: post-comment-events
          content-type: application/json
        followEvent-in-0:
          destination: follow-events
          content-type: application/json
      kafka:
        binder:
          brokers: localhost:9092

eureka:
  client:
    serviceUrl:
      defaultZone: http://localhost:8761/eureka/
    register-with-eureka: true
    fetch-registry: true
  instance:
    hostname: localhost
```

> **Important**: Since both Post Service and Feed Service consume `post-like-events` and `post-comment-events`, Kafka needs distinct **consumer groups** for each. Spring Cloud Stream assigns the consumer group automatically based on the `spring.application.name`, so this works out of the box — `post-service` group and `feed-service` group each get their own copy of every event.

---

## 11. Summary of All Changes

| Area | New Files | Modified Files |
|---|---|---|
| Feed Service (`feed/`) | 22 | 0 |
| User Service | 1 (`FollowEvent.java`) | 2 (`FollowService.java`, `user-service.yml`) |
| Post Service | 0 | 2 (`PostController.java`, `PostService.java`) |
| Like Service | 0 | 2 (`PostLikeEvent.java`, `LikeService.java`) |
| Post Service (consumer DTO) | 0 | 1 (`PostLikeEvent.java`) |
| Gateway | 0 | 2 (`GatewayConfig.java`, `SecurityConfig.java`) |
| Config Server | 1 (`feed-service.yml`) | 1 (`user-service.yml`) |
| **Total** | **24** | **10** |

---

## 12. Startup Order

```
1. Docker Compose (MySQL, MongoDB, Kafka, Redis, Elasticsearch)
2. Eureka Server     (8761)
3. Config Server     (8888)
4. User Service      (8081)
5. Post Service      (8082)
6. Like Service      (8087)
7. Comment Service   (8088)
8. Search Service    (8084)
9. Feed Service      (8089)  ← NEW
10. Gateway          (8080)
```

---

## 13. Port Allocation (Updated)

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
| **Feed Service** | **8089** |

---

## 14. Testing Checklist

- [ ] Follow a user → verify `follow-events` Kafka event published
- [ ] Create a post → verify it appears in followers' `feed:following:{userId}` Redis set
- [ ] `GET /api/feed/following` → returns posts from followed users, newest first
- [ ] Like several posts with specific tags → verify `interests:{userId}` Redis hash updates
- [ ] `GET /api/feed/explore` → returns posts with matching tags from non-followed users
- [ ] Like/comment on posts → verify `trending:posts` Redis sorted set scores increase
- [ ] `GET /api/feed/trending` → returns top-scoring posts
- [ ] Unfollow a user → verify follow graph updated in MongoDB
- [ ] Cold start (new user, empty Redis) → feed falls back to Post Service query
