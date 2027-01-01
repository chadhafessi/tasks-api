package com.example.tasks;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
public class RequestLogFilter extends OncePerRequestFilter {
    private static final Logger log = LoggerFactory.getLogger(RequestLogFilter.class);

    @Override
    protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res,
            FilterChain chain) throws ServletException, IOException {
        long start = System.currentTimeMillis();
        res.setHeader("X-Content-Type-Options", "nosniff");
        res.setHeader("Cross-Origin-Resource-Policy", "same-origin");
        try {
            chain.doFilter(req, res);
        } catch (IOException | ServletException | RuntimeException e) {
            log.error("{} {} failed durationMs={}", req.getMethod(), req.getRequestURI(),
                    System.currentTimeMillis() - start, e);
            throw e;
        }
        log.info("{} {} status={} durationMs={}", req.getMethod(), req.getRequestURI(),
                res.getStatus(), System.currentTimeMillis() - start);
    }
}