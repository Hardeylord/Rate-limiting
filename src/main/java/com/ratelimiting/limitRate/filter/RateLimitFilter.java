package com.ratelimiting.limitRate.filter;

import com.ratelimiting.limitRate.service.RateLimitService;
import io.github.bucket4j.Bucket;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class RateLimitFilter extends OncePerRequestFilter {

    private final RateLimitService rateLimitService;

    public RateLimitFilter(RateLimitService rateLimitService) {
        this.rateLimitService = rateLimitService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        String ipAddress = getClinetIp(request);
        Bucket tokenBucket = rateLimitService.resolveBucket(ipAddress);

        var probe = tokenBucket.tryConsumeAndReturnRemaining(1);

        if (probe.isConsumed()){
            response.addHeader("X-Rate-Limit-Remaining", String.valueOf(probe.getRemainingTokens()));
            filterChain.doFilter(request, response);
            return;
        }
        var waitToRefill = probe.getNanosToWaitForRefill() / 1_000_000_000;
        response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
        response.setHeader("X-Rate-Limit-Retry-After-Seconds", String.valueOf(waitToRefill));
        response.setContentType("application/json");

        String jsonResponse = """
                {
                "status": %s,
                "error": "Too Many Requests.",
                "message": "",
                "retryAfterSeconds": %s
                }
                """.formatted(HttpStatus.TOO_MANY_REQUESTS.value(), waitToRefill);

                response.getWriter().write(jsonResponse);
    }

    private String getClinetIp(HttpServletRequest request){
        String xfHeader = request.getHeader("X-Forwarded-For");
        String ip = null;
        if (xfHeader == null || xfHeader.isEmpty()){
             ip = request.getRemoteAddr();
            System.out.println("No X-Forwarded-For header, using RemoteAddr: " + ip);
        }

        if ("0:0:0:0:0:0:0:1".equals(ip) || "::1".equals(ip)) {
            ip = "127.0.0.1";
        }
        return ip;

//        return xfHeader.split(",")[0].trim();
    }
}
