package com.project.fcm.identify_service.configs;

import com.project.fcm.identify_service.dtos.GoogleUser;
import com.project.fcm.identify_service.models.User;
import com.project.fcm.identify_service.services.GoogleVerifierService;
import com.project.fcm.identify_service.services.JwtService;
import com.project.fcm.identify_service.services.UserService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final UserService userService;
    private final GoogleVerifierService googleVerifierService;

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

        String token = authHeader.substring(7);
        GoogleUser googleUser = googleVerifierService.verify(token);
        if (googleUser == null) {
            filterChain.doFilter(request, response);
            return;
        }

        User user = userService.findUserByEmail(googleUser.getEmail());

//        if (!jwtService.validateToken(token)) {
//            filterChain.doFilter(request, response);
//            return;
//        }
//
//        String userId = jwtService.extractId(token);
//        User user = userService.findUserById(UUID.fromString(userId));



        List<GrantedAuthority> authorities = List.of(new SimpleGrantedAuthority("ROLE_" + user.getRole().getName().toUpperCase()));
        UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(user, null, authorities);

        SecurityContextHolder.getContext().setAuthentication(authentication);

        filterChain.doFilter(request, response);
    }
}
