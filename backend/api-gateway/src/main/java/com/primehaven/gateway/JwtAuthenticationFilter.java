package com.primehaven.gateway;

import com.primehaven.auth.JwtAccessPolicy;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Component
public class JwtAuthenticationFilter implements GlobalFilter, Ordered {

    private final JwtService jwtService;

    public JwtAuthenticationFilter(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getURI().getPath();

        if (HttpMethod.OPTIONS.equals(request.getMethod())
                || path.startsWith("/api/auth/")
                || path.equals("/api/auth")
                || path.equals("/actuator/health")
                || path.startsWith("/eureka")) {
            return chain.filter(exchange);
        }

        String service = JwtAccessPolicy.serviceForPath(path);
        if (service == null) {
            return forbidden(exchange);
        }
        if (JwtAccessPolicy.isAllowed(service, request.getMethod().name(), path, null)) {
            return chain.filter(exchange);
        }

        HttpHeaders headers = request.getHeaders();
        String authHeader = headers.getFirst(HttpHeaders.AUTHORIZATION);

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return unauthorized(exchange);
        }

        Claims claims;
        try {
            claims = jwtService.parseClaims(authHeader.substring("Bearer ".length()));
        } catch (JwtException | IllegalArgumentException exception) {
            return unauthorized(exchange);
        }

        String role = claims.get("role", String.class);
        if (claims.getSubject() == null || claims.getSubject().isBlank()) {
            return unauthorized(exchange);
        }
        if (!JwtAccessPolicy.isAllowed(service, request.getMethod().name(), path, role)) {
            return forbidden(exchange);
        }

        ServerHttpRequest mutatedRequest = request.mutate().headers(requestHeaders -> {
            requestHeaders.remove("X-User-Email");
            requestHeaders.remove("X-User-Role");
            requestHeaders.set("X-User-Email", claims.getSubject());
            requestHeaders.set("X-User-Role", role);
        }).build();

        return chain.filter(exchange.mutate().request(mutatedRequest).build());
    }

    private Mono<Void> unauthorized(ServerWebExchange exchange) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(HttpStatus.UNAUTHORIZED);
        return response.setComplete();
    }

    private Mono<Void> forbidden(ServerWebExchange exchange) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(HttpStatus.FORBIDDEN);
        return response.setComplete();
    }

    @Override
    public int getOrder() {
        return -1;
    }
}
