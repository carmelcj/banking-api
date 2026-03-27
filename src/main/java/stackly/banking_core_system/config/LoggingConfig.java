package stackly.banking_core_system.config;


import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.IOException;

@Configuration
@Slf4j
public class LoggingConfig {

    /**
     * Servlet filter that logs every inbound HTTP request and its response status.
     */
    @Bean
    public Filter requestLoggingFilter() {
        return new Filter() {
            @Override
            public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
                    throws IOException, ServletException {
                HttpServletRequest  httpReq  = (HttpServletRequest)  req;
                HttpServletResponse httpRes  = (HttpServletResponse) res;
                long start = System.currentTimeMillis();
                try {
                    chain.doFilter(req, res);
                } finally {
                    long elapsed = System.currentTimeMillis() - start;
                    log.info("[{}] {} {} → {} ({}ms)",
                            httpReq.getMethod(),
                            httpReq.getRequestURI(),
                            httpReq.getQueryString() != null ? "?" + httpReq.getQueryString() : "",
                            httpRes.getStatus(),
                            elapsed);
                }
            }
        };
    }
}