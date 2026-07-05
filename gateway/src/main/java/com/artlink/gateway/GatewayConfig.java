package com.artlink.gateway;

import org.springframework.cloud.gateway.filter.ratelimit.KeyResolver;
import org.springframework.cloud.gateway.filter.ratelimit.RedisRateLimiter;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import reactor.core.publisher.Mono;

@Configuration
public class GatewayConfig {
//    @Bean
//    public RedisRateLimiter redisRateLimiter() {
//        return new RedisRateLimiter(
//                10,
//                20,
//                1);
//    }

    //    @Bean
//    public KeyResolver hostNameKeyResolver(){
//        return exchange -> Mono.just(exchange.getRequest().getRemoteAddress().getHostName());
//    }
    @Bean
    public KeyResolver userKeyResolver() {
        return exchange ->
                Mono.justOrEmpty(exchange.getRequest()
                                .getHeaders()
                                .getFirst("X-User-ID"))
                        .switchIfEmpty(Mono.just("anonymous"));
    }


    @Bean
    public RouteLocator customRouteLocator(RouteLocatorBuilder routeLocatorBuilder) {
        return routeLocatorBuilder.routes()
                .route("post-service", r -> r
                        .path("/api/posts/**")
                        .uri("lb://POST-SERVICE")
                )
                .route("media-service",r->r
                        .path("/api/media/**")
                        .uri("lb://MEDIA-SERVICE")
                )
                .route("user-service", r -> r
                        .path("/api/users/**","/api/admin/**")
                        .uri("lb://USER-SERVICE")
                )
                .route("search-service",r->r
                        .path("/api/search/**")
                        .uri("lb://SEARCH-SERVICE")
                )
                .route("like-service", r -> r
                        .path("/api/likes/**")
                        .uri("lb://LIKE-SERVICE")
                )
                .route("comment-service", r -> r
                        .path("/api/comments/**")
                        .uri("lb://COMMENT-SERVICE")
                )
                .route("gamification-service", r -> r
                        .path("/api/gamification/**")
                        .uri("lb://GAMIFICATION-SERVICE")
                )
                .route("message-service", r -> r
                        .path("/api/message/**")
                        .uri("lb://MESSAGE-SERVICE")
                )
                .route("message-ws", r -> r
                        .path("/ws")
                        .uri("lb:ws://MESSAGE-SERVICE")
                )
                .build();
    }
}
