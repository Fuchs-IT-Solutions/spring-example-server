package com.fuchsitsolutions.taskmanager.security;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Rate Limiting via Bucket4j.
 * <p>
 * Zwei Limits:
 * <ul>
 *   <li><b>/api/v1/auth/**</b>: 5 req / min — Brute-Force-Schutz.</li>
 *   <li>Sonstige API-Pfade: 100 req / min — DoS-/Abuse-Schutz.</li>
 * </ul>
 * Schlüssel: Remote-IP (in Produktion hinter Proxy: X-Forwarded-For verwenden,
 * siehe {@code server.forward-headers-strategy=framework}).
 * <p>
 * ISO 27001 A.8.20 (Network Security), A.8.5 (Secure Authentication),
 * NIS2 Art. 21(2)(i).
 */
@Slf4j
@Component
public class RateLimitFilter extends OncePerRequestFilter {

    private static final Bandwidth AUTH_LIMIT = Bandwidth.builder()
            .capacity(5)
            .refillIntervally(5, Duration.ofMinutes(1))
            .build();

    private static final Bandwidth API_LIMIT = Bandwidth.builder()
            .capacity(100)
            .refillIntervally(100, Duration.ofMinutes(1))
            .build();

    private final Map<String, Bucket> authBuckets = new ConcurrentHashMap<>();
    private final Map<String, Bucket> apiBuckets = new ConcurrentHashMap<>();

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        String path = request.getRequestURI();
        if (!path.startsWith("/api/")) {
            filterChain.doFilter(request, response);
            return;
        }

        String clientKey = resolveClientKey(request);
        boolean authPath = path.startsWith("/api/v1/auth/");
        Bucket bucket = authPath
                ? authBuckets.computeIfAbsent(clientKey, k -> Bucket.builder().addLimit(AUTH_LIMIT).build())
                : apiBuckets.computeIfAbsent(clientKey, k -> Bucket.builder().addLimit(API_LIMIT).build());

        if (bucket.tryConsume(1)) {
            filterChain.doFilter(request, response);
            return;
        }

        log.warn("Rate limit exceeded: client={}, path={}", clientKey, path);
        response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setHeader(HttpHeaders.RETRY_AFTER, "60");
        response.getWriter().write("""
                {"status":429,"error":"Too Many Requests","message":"Rate limit exceeded"}""");
    }

    private static String resolveClientKey(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            return forwarded.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
