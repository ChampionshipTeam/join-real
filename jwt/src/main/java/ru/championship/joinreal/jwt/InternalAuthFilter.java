package ru.championship.joinreal.jwt;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;

@Slf4j
public class InternalAuthFilter extends OncePerRequestFilter {

    private final String systemToken;

    public InternalAuthFilter(String systemToken) {
        this.systemToken = systemToken;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        
        String authHeader = request.getHeader("Authorization");

        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            if (token.equals(systemToken)) {
                log.info("System authentication successful for request: {}", request.getRequestURI());
                // Создаем аутентификацию для системы с ролью INTERNAL
                UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
                        "SYSTEM",
                        null,
                        Collections.singletonList(new SimpleGrantedAuthority("ROLE_INTERNAL"))
                );
                SecurityContextHolder.getContext().setAuthentication(auth);
            } else {
                log.debug("Bearer token present but does not match system token");
            }
        }

        filterChain.doFilter(request, response);
    }
}
