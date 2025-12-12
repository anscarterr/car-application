package com.example.carsecurity.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.web.filter.OncePerRequestFilter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(JwtAuthenticationFilter.class);

    private final JwtUtil jwtUtil;
    private final AppUserDetailsService userDetailsService;

    public JwtAuthenticationFilter(JwtUtil jwtUtil, AppUserDetailsService userDetailsService){
        this.jwtUtil = jwtUtil;
        this.userDetailsService = userDetailsService;
    }

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest req,
                                    @NonNull HttpServletResponse res,
                                    @NonNull FilterChain chain) throws ServletException, IOException {
        String header = req.getHeader("Authorization");

        if (header == null || !header.startsWith("Bearer ")) {
            // нет заголовка - пропускаем дальше
            chain.doFilter(req, res);
            return;
        }

        String token = header.substring(7);
        String username = null;

        try {
            username = jwtUtil.extractUsername(token);
            log.debug("JWT token extracted username: {}", username);
        } catch (Exception e) {
            log.debug("Failed to extract username from JWT: {}", e.getMessage());
            // не устанавливаем auth — дальше Spring вернёт 401/403
            chain.doFilter(req, res);
            return;
        }

        try {
            if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                UserDetails userDetails = userDetailsService.loadUserByUsername(username);
                if (userDetails == null) {
                    log.debug("UserDetailsService returned null for username {}", username);
                } else {
                    boolean valid = jwtUtil.validateToken(token, userDetails);
                    log.debug("JWT validateToken for {} => {}", username, valid);
                    if (valid) {
                        var auth = new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
                        auth.setDetails(new WebAuthenticationDetailsSource().buildDetails(req));
                        SecurityContextHolder.getContext().setAuthentication(auth);
                        log.debug("Authentication set for user: {} authorities: {}", username, userDetails.getAuthorities());
                    } else {
                        log.debug("Token validation failed for user {}", username);
                    }
                }
            }
        } catch (Exception ex) {
            log.error("Error while setting authentication: {}", ex.getMessage(), ex);
        }

        chain.doFilter(req, res);
    }
}
