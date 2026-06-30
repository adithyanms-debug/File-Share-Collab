package com.example.FileShareCollab.security;

import com.example.FileShareCollab.service.jwt.AppUserDetailsService;
import com.example.FileShareCollab.service.jwt.JwtService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class JwtRequestFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final AppUserDetailsService appUserDetailsService;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        if (request.getServletPath().equals("/api/v1/auth/login")
                || request.getServletPath().equals("/api/v1/auth/register")
                || request.getServletPath().equals("/api/v1/auth/refresh")) {

            filterChain.doFilter(request, response);
            return;
        }

        String authHeader = request.getHeader("Authorization");
        String jwt = null;
        String email = null;

        System.out.println("AUTH HEADER → " + authHeader);

        // Extract JWT
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            jwt = authHeader.substring(7);

            System.out.println("JWT EXTRACTED → " + jwt);

            // ================= FIX AREA 1 =================
            try {
                email = jwtService.extractUsername(jwt);
                System.out.println("EMAIL FROM TOKEN → " + email);
            } catch (Exception e) {
                System.out.println("❌ JWT PARSE ERROR → " + e.getMessage());
                // Return 401 immediately — do NOT continue the chain without authentication
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.getWriter().write("Invalid or expired JWT token");
                return;
            }
        } else {
            // No Bearer token present for a protected route → return 401
            System.out.println("❌ NO AUTH HEADER or not Bearer");
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write("Authorization header missing or malformed");
            return;
        }

        System.out.println("AUTH BEFORE SECURITY CONTEXT → " +
                SecurityContextHolder.getContext().getAuthentication());

        // Authenticate user
        if (email != null &&
                SecurityContextHolder.getContext().getAuthentication() == null) {

            System.out.println("LOADING USER FROM DB...");

            UserDetails userDetails =
                    appUserDetailsService.loadUserByUsername(email);

            System.out.println("USER LOADED → " + userDetails.getUsername());

            // ================= FIX AREA 2 =================
            boolean isValid = false;
            try {
                isValid = jwtService.isTokenValid(jwt, userDetails);
            } catch (Exception e) {
                System.out.println("❌ TOKEN VALIDATION ERROR → " + e.getMessage());
            }

            System.out.println("TOKEN VALID → " + isValid);

            if (isValid) {

                UsernamePasswordAuthenticationToken authToken =
                        new UsernamePasswordAuthenticationToken(
                                userDetails,
                                null,
                                userDetails.getAuthorities()
                        );

                authToken.setDetails(
                        new WebAuthenticationDetailsSource().buildDetails(request)
                );

                SecurityContextHolder.getContext().setAuthentication(authToken);

                // ================= FIX AREA 3 =================
                System.out.println("AUTH SET SUCCESSFULLY");
            } else {
                System.out.println("❌ AUTH NOT SET (INVALID TOKEN)");
            }
        }

        System.out.println("AUTH AFTER SECURITY CONTEXT → " +
                SecurityContextHolder.getContext().getAuthentication());

        filterChain.doFilter(request, response);

        System.out.println("================ FILTER END ================\n");
    }
}