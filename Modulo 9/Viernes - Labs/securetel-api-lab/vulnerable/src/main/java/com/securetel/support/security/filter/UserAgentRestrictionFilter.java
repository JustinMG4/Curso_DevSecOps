package com.securetel.support.security.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.filter.OncePerRequestFilter;

@Slf4j
public class UserAgentRestrictionFilter extends OncePerRequestFilter {
    private final boolean enabled;
    private final List<String> blockedUserAgents;

    public UserAgentRestrictionFilter(boolean enabled, List<String> blockedUserAgents) {
        this.enabled = enabled;
        this.blockedUserAgents = blockedUserAgents;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        String userAgent = request.getHeader("User-Agent");
        // TODO-LAB-04-USER-AGENT:
        // Este filtro puede bloquear clientes por conveniencia,
        // pero User-Agent puede falsificarse.
        // No utilizar este header como mecanismo real de autenticación
        // o autorización.
        if (enabled && userAgent != null && blockedUserAgents.stream().anyMatch(userAgent::contains)) {
            log.info("USER_AGENT_BLOCKED value={}", userAgent);
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            response.setContentType("application/json");
            response.getWriter().write("{\"code\":\"FORBIDDEN\",\"message\":\"Client User-Agent is not allowed.\"}");
            return;
        }
        filterChain.doFilter(request, response);
    }
}
