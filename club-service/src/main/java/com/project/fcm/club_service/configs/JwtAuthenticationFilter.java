package com.project.fcm.club_service.configs;

import com.project.fcm.club_service.utils.BlacklistService;
import com.project.fcm.club_service.utils.JwtService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final BlacklistService blacklistService;

    private static final Map<String, List<String>> WHITELIST_BY_METHOD = Map.of(
            "GET", List.of(
                    "/clubs",
                    "/clubs/search",
                    "/clubs/me/follow",
                    "/clubs/.*/members",
                    "/clubs/.*/fund",
                    "/clubs/.*/fund/transaction"
            ),
            "POST", List.of(
                    "/clubs/.*/follow"
            ),
            "DELETE", List.of(
                    "/clubs/.*/unfollow"
            )
    );


    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    @NonNull HttpServletResponse response,
                                    @NonNull FilterChain filterChain)

            throws ServletException, IOException {

        String authHeader = request.getHeader("Authorization");

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = authHeader.substring(7).trim();
        if (token.split("\\.").length != 3) {
            response.setContentType("application/json");
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write("{\"error\": \"Invalid JWT format\"}");
            return;
        }

        if (!jwtService.isTokenValid(token)) {
            filterChain.doFilter(request, response);
            return;
        }

        if (blacklistService.isBlacklisted(token)) {
            response.setContentType("application/json");
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write("{\"error\": \"Invalid or revoked token\"}");
            return;
        }

        String userId = jwtService.extractUserId(token);
        String role = jwtService.extractRole(token);
        boolean isBanned = jwtService.extractIsBanned(token);
        String bannedUntilStr = jwtService.extractBannedUntil(token);

        List<GrantedAuthority> authorities = List.of(new SimpleGrantedAuthority("ROLE_" + role.toUpperCase()));

        if (isBanned && bannedUntilStr != null) {
            LocalDateTime bannedUntil = LocalDateTime.parse(bannedUntilStr);
            if (bannedUntil.isBefore(LocalDateTime.now())) {
                isBanned = false;
            }
        }

        UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(userId, token,
                authorities);

        if (isBanned) {
            String path = request.getServletPath();
            String method = request.getMethod();

            List<String> allowedPatterns = WHITELIST_BY_METHOD.getOrDefault(method, List.of());

            boolean allowed = allowedPatterns.stream().anyMatch(path::matches);

            if (!allowed) {
                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                response.setContentType("application/json");
                response.getWriter().write("{\"error\": \"You are banned until " + bannedUntilStr + "\"}");
                return;
            }
        }

        SecurityContextHolder.getContext().setAuthentication(authentication);

        filterChain.doFilter(request, response);
    }
}