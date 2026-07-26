package com.askPdf.backend.security.jwt;

import com.askPdf.backend.jwt.JwtService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.ArrayList;

@RequiredArgsConstructor
@Component
public class JwtFilter extends OncePerRequestFilter {

    private final JwtService jwtService;

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain
    ) throws ServletException, IOException {

        try {
            // STEP 1: Get Authorization header
            String authHeader = request.getHeader("Authorization");

            // STEP 2: Check if header exists and starts with "Bearer "
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                filterChain.doFilter(request, response);
                return;
            }

            // STEP 3: Extract token (remove "Bearer " prefix)
            String token = authHeader.substring(7);

            // STEP 4: Validate token
            if (!jwtService.isTokenValid(token)) {
                response.setStatus(401);
                response.getWriter().write("Invalid or expired token");
                return;
            }

            // STEP 5: Extract username from token
            String username = jwtService.extractUsername(token);

            // STEP 6: Check if user already authenticated
            if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {

                // STEP 7: Create authentication token
                UsernamePasswordAuthenticationToken authToken =
                        new UsernamePasswordAuthenticationToken(
                                username,
                                null,
                                new ArrayList<>()  // authorities/permissions
                        );

                // STEP 8: Set in SecurityContext
                SecurityContextHolder.getContext().setAuthentication(authToken);
            }

            // STEP 9: Continue to next filter
            filterChain.doFilter(request, response);

        } catch (Exception e) {
            response.setStatus(401);
            response.getWriter().write("Authentication failed: " + e.getMessage());
        }
    }
}