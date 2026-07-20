// Filter is component that intercepts every HTTP request before it
// reaches controller or microservice

// keep all request interception and security logic in one place.

// JwtAuthenticationFilter is responsible for checking every incoming request.


package com.learning.api_gateways.Filter;

import com.learning.api_gateways.Util.JwtUtil;
// GatewayFilter is interface provided by Spring Cloud Gateway
// this class should inspect every HTTP request.
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilter;
// hold response data before sending it back to client.
// Spring converts JSON string into bytes using DataBuffer.
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;     // Represents HTTP Status Codes
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;     // Represents HTTP Response that will be sent back to client
import org.springframework.stereotype.Component;    // // Spring automatically creates one object of this class and marks this as bean
import org.springframework.web.server.ServerWebExchange;    // contains everything related to one HTTP request.
// Spring Cloud Gateway is built on Spring WebFlux which is reactive.
import reactor.core.publisher.Mono; // A task that will produce zero or one result

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;

@Slf4j  // Logger is automatically created
@Component  // Spring creates one object
@RequiredArgsConstructor

// This class will execute before forwarding requests through API Gateway.
public class JwtAuthenticationFilter implements GatewayFilter   // GatewayFilter - Interface that defines how filters work in Spring Cloud Gateway
{

    private final JwtUtil jwtUtil;

    // URLs that do NOT need JWT token
    // login endpoint must be open — user doesn't have token yet
    private static final List<String> OPEN_ENDPOINTS = Arrays.asList(
            "/auth/login",
            "/actuator"
    );


    @Override   // Override - means this method is implementing/overriding filter method from GatewayFilter interface
    // Spring Cloud Gateway automatically calls this method whenever request reaches API Gateway
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain)  // GatewayFilterChain - object that represents rest of filter chain
    {   // ServerWebExchange exchange - object contains entire HTTP request and response.

        ServerHttpRequest request = exchange.getRequest();  // extracts HTTP request from exchange.
        String path = request.getURI().getPath();   // gets path from request URL.

        log.info("Request path: {}", path);


        // Check if this URL is open (no token needed)
        // stream() creates Stream of elements in List
        // anyMatch() checks if any element of Stream matches given condition
        boolean isOpenEndpoint = OPEN_ENDPOINTS.stream()
                .anyMatch(path::contains);

        if (isOpenEndpoint)
        {
            // Skip JWT check — forward request directly
            return chain.filter(exchange);
        }

        // Check if Authorization header exists
        String authHeader = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);

        if (authHeader == null) {
            return onError(exchange, "Authorization header missing", HttpStatus.UNAUTHORIZED);
        }

        // Authorization header must start with "Bearer "
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return onError(exchange, "Invalid Authorization header format", HttpStatus.UNAUTHORIZED);
        }

        // Extract token — remove "Bearer " prefix
        String token = authHeader.substring(7);

        // Validate the token
        if (!jwtUtil.validateToken(token)) {
            return onError(exchange, "Invalid or expired JWT token", HttpStatus.UNAUTHORIZED);
        }

        // Token is valid — extract user info and add to request headers
        // So downstream services (employee, department) know who made the request
        String username = jwtUtil.extractUsername(token);
        String role = jwtUtil.extractRole(token);

        log.info("JWT valid for user: {} with role: {}", username, role);

        // Add username and role to forwarded request headers
        ServerHttpRequest modifiedRequest = request.mutate()
                .header("X-Auth-Username", username)
                .header("X-Auth-Role", role)
                .build();

        return chain.filter(exchange.mutate().request(modifiedRequest).build());

    }



    // Return error response
    private Mono<Void> onError(ServerWebExchange exchange, String message, HttpStatus status)
    {   // Mono - represent one asynchronous result  // Void - no result  // HttpStatus - HTTP status code  // ServerWebExchange - object contains entire HTTP request and response
        log.error("JWT Filter Error: {}", message);
        ServerHttpResponse response = exchange.getResponse();   // Get HTTP response object.
        response.setStatusCode(status);
        response.getHeaders().add("Content-Type", "application/json");  // Every HTTP response contains headers.

        // This creates JSON response body
        String body = "{\"error\": \"" + message + "\", \"status\": " + status.value() + "}";

        // DataBuffer as container that holds bytes until they are sent to client.
        DataBuffer buffer = response.bufferFactory()    // Spring WebFlux writes response data using DataBuffer.
                .wrap(body.getBytes(StandardCharsets.UTF_8));   // Convert String into bytes  // Wrap bytes into DataBuffer

        // Mono.just(buffer) creates reactive publisher containing response body.
        return response.writeWith(Mono.just(buffer));   // writeWith(...) writes that buffer to HTTP response.
    }

}
