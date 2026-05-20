package com.lostfound.gateway.filter;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.lostfound.gateway.config.GatewayAuthProperties;
import com.lostfound.gateway.config.JwtProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

@Component
public class JwtAuthenticationGlobalFilter implements GlobalFilter, Ordered {

    private static final Logger log = LoggerFactory.getLogger(JwtAuthenticationGlobalFilter.class);
    private static final String BEARER_PREFIX = "Bearer ";
    private static final Pattern PUBLIC_CLUE_DETAIL_PATTERN = Pattern.compile("^/api/clues/\\d+$");

    private final GatewayAuthProperties authProperties;
    private final JwtProperties jwtProperties;
    private final ObjectMapper objectMapper;
    private final AntPathMatcher pathMatcher = new AntPathMatcher();
    private SecretKey secretKey;

    public JwtAuthenticationGlobalFilter(
            GatewayAuthProperties authProperties,
            JwtProperties jwtProperties,
            ObjectMapper objectMapper
    ) {
        this.authProperties = authProperties;
        this.jwtProperties = jwtProperties;
        this.objectMapper = objectMapper;
    }

    @PostConstruct
    public void init() {
        if (!StringUtils.hasText(jwtProperties.getSecret())) {
            throw new IllegalStateException("security.jwt.secret must be configured");
        }
        this.secretKey = Keys.hmacShaKeyFor(resolveKeyBytes(jwtProperties.getSecret()));
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        if (HttpMethod.OPTIONS.equals(request.getMethod())
                || isWhitelisted(request.getPath().value())
                || isPublicAnonymousRead(request)) {
            return chain.filter(exchange);
        }

        String authorization = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        if (!StringUtils.hasText(authorization) || !authorization.startsWith(BEARER_PREFIX)) {
            return writeUnauthorized(exchange.getResponse(), "缺少登录凭证");
        }

        String token = authorization.substring(BEARER_PREFIX.length());
        Claims claims;
        try {
            claims = Jwts.parser()
                    .verifyWith(secretKey)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
        } catch (JwtException | IllegalArgumentException exception) {
            log.debug("Gateway rejected invalid jwt: {}", exception.getMessage());
            return writeUnauthorized(exchange.getResponse(), "无效或已过期的登录凭证");
        }

        ServerHttpRequest mutatedRequest = request.mutate()
                .header("X-User-Id", claims.getSubject())
                .header("X-Username", safeValue(claims.get("username", String.class)))
                .header("X-User-Nickname", safeValue(claims.get("nickname", String.class)))
                .header("X-User-Roles", joinRoles(claims.get("roles", List.class)))
                .build();
        return chain.filter(exchange.mutate().request(mutatedRequest).build());
    }

    @Override
    public int getOrder() {
        return -100;
    }

    private boolean isWhitelisted(String path) {
        return authProperties.getWhitelist().stream().anyMatch(pattern -> pathMatcher.match(pattern, path));
    }

    private boolean isPublicAnonymousRead(ServerHttpRequest request) {
        if (!HttpMethod.GET.equals(request.getMethod())) {
            return false;
        }

        String path = request.getPath().value();
        return "/api/clues".equals(path)
                || "/api/clues/search".equals(path)
                || PUBLIC_CLUE_DETAIL_PATTERN.matcher(path).matches();
    }

    private Mono<Void> writeUnauthorized(ServerHttpResponse response, String message) {
        response.setStatusCode(HttpStatus.UNAUTHORIZED);
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
        DataBuffer buffer = response.bufferFactory().wrap(toJsonBytes(message));
        return response.writeWith(Mono.just(buffer));
    }

    private byte[] toJsonBytes(String message) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("success", false);
        payload.put("status", HttpStatus.UNAUTHORIZED.value());
        payload.put("message", message);
        payload.put("data", null);
        payload.put("timestamp", LocalDateTime.now().toString());
        try {
            return objectMapper.writeValueAsBytes(payload);
        } catch (JsonProcessingException exception) {
            return ("{\"success\":false,\"status\":401,\"message\":\"" + message + "\",\"data\":null}")
                    .getBytes(StandardCharsets.UTF_8);
        }
    }

    private String joinRoles(List<?> rawRoles) {
        if (rawRoles == null || rawRoles.isEmpty()) {
            return "";
        }
        return rawRoles.stream().map(String::valueOf).toList().stream().reduce((left, right) -> left + "," + right).orElse("");
    }

    private String safeValue(String value) {
        return value == null ? "" : value;
    }

    private byte[] resolveKeyBytes(String secret) {
        try {
            return Decoders.BASE64.decode(secret);
        } catch (IllegalArgumentException ignored) {
            return secret.getBytes(StandardCharsets.UTF_8);
        }
    }
}
