package com.ducquyet.ecommerce_platform.common.filter;

import com.ducquyet.ecommerce_platform.common.error.CommonErrorCode;
import com.ducquyet.ecommerce_platform.common.error.ProblemDetailWriter;
import com.ducquyet.ecommerce_platform.infrustructure.RateLimitService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NullMarked;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Duration;

@Component
@RequiredArgsConstructor
@Order(Ordered.HIGHEST_PRECEDENCE)
public class IPRateLimitFilter extends OncePerRequestFilter {
    private final RateLimitService rateLimitService;
    private final ProblemDetailWriter problemDetailWriter;
    private final static String KEY_PREFIX = "rate-limit:ip:";

    @Override
    @NullMarked
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        String ip = request.getRemoteAddr();
        if (!rateLimitService.tryAcquire(KEY_PREFIX + ip, 5, Duration.ofSeconds(20))) {
            problemDetailWriter.write(request, response, CommonErrorCode.TOO_MANY_REQUESTS, "Too many request");
            return;
        }
        filterChain.doFilter(request, response);
    }
}
