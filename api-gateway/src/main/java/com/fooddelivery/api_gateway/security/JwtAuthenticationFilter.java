package com.fooddelivery.api_gateway.security;

import com.fooddelivery.api_gateway.exception.GatewayUnauthorizedException;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.servlet.HandlerExceptionResolver;

import java.io.IOException;
import java.util.Collections;
import java.util.Enumeration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 10)
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final HandlerExceptionResolver exceptionResolver;

    public JwtAuthenticationFilter(
            JwtUtil jwtUtil,
            @Qualifier("handlerExceptionResolver") HandlerExceptionResolver exceptionResolver) {
        this.jwtUtil = jwtUtil;
        this.exceptionResolver = exceptionResolver;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {

        if (HttpMethod.OPTIONS.matches(request.getMethod()) || isPublicEndpoint(request)) {
            filterChain.doFilter(request, response);
            return;
        }

        String authHeader = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            exceptionResolver.resolveException(
                    request,
                    response,
                    null,
                    new GatewayUnauthorizedException("Missing or invalid Authorization header")
            );
            return;
        }

        String token = authHeader.substring(7);
        try {
            Claims claims = jwtUtil.validateAndExtractClaims(token);
            String userId = claims.getSubject();
            String role = claims.get("role", String.class);

            HttpServletRequest mutatedRequest = wrapRequestWithUserHeaders(request, userId, role);
            filterChain.doFilter(mutatedRequest, response);
        } catch (JwtException | IllegalArgumentException ex) {
            exceptionResolver.resolveException(
                    request,
                    response,
                    null,
                    new GatewayUnauthorizedException("Invalid or expired JWT token")
            );
        }
    }

    private boolean isPublicEndpoint(HttpServletRequest request) {
        String path = request.getRequestURI();
        String method = request.getMethod();

        if (path.startsWith("/api/auth")
                || path.startsWith("/swagger-ui")
                || path.startsWith("/v3/api-docs")
                || path.startsWith("/webjars")
                || path.startsWith("/actuator")) {
            return true;
        }

        if ("GET".equalsIgnoreCase(method)) {
            // Protected GET endpoints that require JWT validation and X-User-Id injection
            if (path.equals("/api/restaurants/me") || path.equals("/api/delivery-agents/my-fleet")) {
                return false;
            }
            return path.startsWith("/api/restaurants")
                    || path.startsWith("/api/menu")
                    || path.startsWith("/api/delivery-agents");
        }

        return false;
    }

    private HttpServletRequest wrapRequestWithUserHeaders(HttpServletRequest request, String userId, String role) {
        Map<String, String> injectedHeaders = new LinkedHashMap<>();
        if (userId != null) {
            injectedHeaders.put("X-User-Id", userId);
        }
        if (role != null) {
            injectedHeaders.put("X-User-Role", role);
        }

        return new HttpServletRequestWrapper(request) {
            @Override
            public String getHeader(String name) {
                for (Map.Entry<String, String> entry : injectedHeaders.entrySet()) {
                    if (entry.getKey().equalsIgnoreCase(name)) {
                        return entry.getValue();
                    }
                }
                if ("X-User-Id".equalsIgnoreCase(name) || "X-User-Role".equalsIgnoreCase(name)) {
                    return null;
                }
                return super.getHeader(name);
            }

            @Override
            public Enumeration<String> getHeaders(String name) {
                for (Map.Entry<String, String> entry : injectedHeaders.entrySet()) {
                    if (entry.getKey().equalsIgnoreCase(name)) {
                        return Collections.enumeration(List.of(entry.getValue()));
                    }
                }
                if ("X-User-Id".equalsIgnoreCase(name) || "X-User-Role".equalsIgnoreCase(name)) {
                    return Collections.emptyEnumeration();
                }
                return super.getHeaders(name);
            }

            @Override
            public Enumeration<String> getHeaderNames() {
                List<String> names = Collections.list(super.getHeaderNames());
                names.removeIf(h -> "X-User-Id".equalsIgnoreCase(h) || "X-User-Role".equalsIgnoreCase(h));
                names.addAll(injectedHeaders.keySet());
                return Collections.enumeration(names);
            }
        };
    }
}