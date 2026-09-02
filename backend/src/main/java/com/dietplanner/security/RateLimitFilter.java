package com.dietplanner.security;

import com.dietplanner.dto.StandardResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class RateLimitFilter extends OncePerRequestFilter {

    private final Map<String, List<Long>> requestTimesMap = new ConcurrentHashMap<>();
    private static final int MAX_REQUESTS_PER_MINUTE = 10;
    private static final long TIME_WINDOW_MS = 60000; // 1 minute

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String path = request.getRequestURI();

        // Rate limit only Auth sensitive endpoints
        if (path.endsWith("/api/v1/auth/login") || path.endsWith("/api/v1/auth/forgot-password")) {
            String ip = request.getRemoteAddr();
            long now = System.currentTimeMillis();

            requestTimesMap.putIfAbsent(ip, new ArrayList<>());
            List<Long> times = requestTimesMap.get(ip);

            synchronized (times) {
                // Clear times older than 1 minute
                times.removeIf(time -> (now - time) > TIME_WINDOW_MS);

                if (times.size() >= MAX_REQUESTS_PER_MINUTE) {
                    response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
                    response.setContentType(MediaType.APPLICATION_JSON_VALUE);
                    StandardResponse<Void> errorResponse = StandardResponse.error("TOO_MANY_REQUESTS", "Too many attempts. Please try again after a minute.");
                    new ObjectMapper().writeValue(response.getOutputStream(), errorResponse);
                    return;
                }
                times.add(now);
            }
        }

        filterChain.doFilter(request, response);
    }
}
