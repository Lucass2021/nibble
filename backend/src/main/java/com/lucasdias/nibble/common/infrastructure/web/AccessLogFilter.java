package com.lucasdias.nibble.common.infrastructure.web;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.UUID;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.boot.ansi.AnsiColor;
import org.springframework.boot.ansi.AnsiOutput;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Slf4j
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class AccessLogFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        long start = System.nanoTime();

        String requestId = UUID.randomUUID().toString();
        MDC.clear();
        MDC.put("requestId", requestId);
        response.setHeader("X-Request-Id", requestId);

        try {
            filterChain.doFilter(request, response);
        } finally {
            double elapsedMs = (System.nanoTime() - start) / 1_000_000.0;
            log.info(
                    "{} {} {} {} ms",
                    method(request.getMethod()),
                    request.getRequestURI(),
                    status(response.getStatus()),
                    String.format("%.3f", elapsedMs));
        }
    }

    private String method(String method) {
        return AnsiOutput.toString(AnsiColor.YELLOW, method);
    }

    private String status(int status) {
        AnsiColor color = status >= 500
                ? AnsiColor.RED
                : status >= 400 ? AnsiColor.YELLOW : status >= 300 ? AnsiColor.CYAN : AnsiColor.GREEN;
        return AnsiOutput.toString(color, status);
    }
}
