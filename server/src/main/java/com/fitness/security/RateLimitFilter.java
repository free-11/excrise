package com.fitness.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

/** Small per-instance guard for public endpoints; use a shared store when scaling horizontally. */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class RateLimitFilter extends OncePerRequestFilter {

    private static final long WINDOW_MILLIS = 60_000L;

    private final int loginLimit;
    private final int shareLimit;
    private final ConcurrentHashMap<String, Window> windows = new ConcurrentHashMap<>();

    public RateLimitFilter(
            @Value("${security.rate-limit.login-per-minute:10}") int loginLimit,
            @Value("${security.rate-limit.share-per-minute:60}") int shareLimit) {
        this.loginLimit = Math.max(1, loginLimit);
        this.shareLimit = Math.max(1, shareLimit);
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String bucket = bucketFor(request);
        if (bucket == null || allow(bucket, request.getRemoteAddr(), limitFor(bucket))) {
            filterChain.doFilter(request, response);
            return;
        }
        response.setStatus(429);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write("{\"code\":429,\"data\":null,\"message\":\"请求过于频繁，请稍后重试\"}");
    }

    private String bucketFor(HttpServletRequest request) {
        if ("POST".equalsIgnoreCase(request.getMethod())
                && ("/api/v1/auth/login".equals(request.getRequestURI())
                || "/api/v1/auth/register".equals(request.getRequestURI()))) {
            return "login";
        }
        if ("GET".equalsIgnoreCase(request.getMethod())
                && request.getRequestURI().startsWith("/api/v1/shares/")) {
            return "share";
        }
        return null;
    }

    private int limitFor(String bucket) {
        return "login".equals(bucket) ? loginLimit : shareLimit;
    }

    private boolean allow(String bucket, String client, int limit) {
        String key = bucket + ":" + (client == null ? "unknown" : client);
        long now = System.currentTimeMillis();
        AtomicBoolean allowed = new AtomicBoolean(false);
        windows.compute(key, (ignored, current) -> {
            if (current == null || current.expiresAt <= now) {
                allowed.set(true);
                return new Window(now + WINDOW_MILLIS, 1);
            }
            if (current.count < limit) {
                current.count++;
                allowed.set(true);
            }
            return current;
        });
        if (windows.size() > 10_000) {
            windows.entrySet().removeIf(entry -> entry.getValue().expiresAt <= now);
        }
        return allowed.get();
    }

    private static final class Window {
        private final long expiresAt;
        private int count;

        private Window(long expiresAt, int count) {
            this.expiresAt = expiresAt;
            this.count = count;
        }
    }
}
