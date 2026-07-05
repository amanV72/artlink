package com.artlink.gateway.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.ReactiveJwtAuthenticationConverter;
import org.springframework.security.web.server.SecurityWebFilterChain;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;

@Configuration
@EnableWebFluxSecurity
public class SecurityConfig {

    @Bean
    public SecurityWebFilterChain securityFilterChain(ServerHttpSecurity http){
        return http
                .csrf(ServerHttpSecurity.CsrfSpec::disable)
                .authorizeExchange(authorizeExchangeSpec -> authorizeExchangeSpec
                        .pathMatchers(HttpMethod.POST,"/api/users")
                        .permitAll()
                        .pathMatchers("/api/posts/**").hasRole("USER")
                        .pathMatchers("/api/media/**").hasRole("USER")
                        .pathMatchers("/api/search/**").hasRole("USER")
                        .pathMatchers("/api/likes/**").hasRole("USER")
                        .pathMatchers("/api/comments/**").hasRole("USER")
                        .pathMatchers("/api/gamification/**").hasRole("USER")
                        .pathMatchers("/api/users/**").hasRole("USER")
                        .pathMatchers("/api/admin/**").hasRole("ADMIN")
                        .pathMatchers("/api/message/**").hasRole("USER")
                        .pathMatchers("/ws/**")
                        .authenticated()
                        .anyExchange().authenticated())
                .oauth2ResourceServer(oauth-> oauth.jwt(jwt->jwt.jwtAuthenticationConverter(grantedAuthoritiesExtractor())))
                .build();
    }


    private Converter<Jwt, Mono<AbstractAuthenticationToken>> grantedAuthoritiesExtractor(){
        ReactiveJwtAuthenticationConverter jwtAuthenticationConverter= new ReactiveJwtAuthenticationConverter();
        jwtAuthenticationConverter.setJwtGrantedAuthoritiesConverter(jwt->{
            List<String> roles= jwt.getClaimAsMap("resource_access")
                    .entrySet().stream()
                    .filter(entry->entry.getKey().equals("oauth2-artlink-pkce"))
                    .flatMap(entry->((Map<String,List<String>>) entry.getValue())
                            .get("roles").stream())
                    .toList();
            System.out.println("Extracted roles: "+roles);

            return Flux.fromIterable(roles)
                    .map(role->new SimpleGrantedAuthority("ROLE_"+role));
        });
        return jwtAuthenticationConverter;
    }
}
