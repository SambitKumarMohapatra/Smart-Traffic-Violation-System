package com.smarttraffic.traffic_violation_system.config;

import com.smarttraffic.traffic_violation_system.entity.AppUser;
import com.smarttraffic.traffic_violation_system.repository.UserRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;
import java.util.Optional;

public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final UserRepository userRepository;

    public JwtAuthFilter(JwtUtil jwtUtil, UserRepository userRepository) {
        this.jwtUtil = jwtUtil;
        this.userRepository = userRepository;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        try {
            String jwt = parseJwt(request);
            if (jwt != null && jwtUtil.validateToken(jwt)) {
                String username = jwtUtil.getUsernameFromToken(jwt);
                String role = jwtUtil.getRoleFromToken(jwt);

                Optional<AppUser> userOpt = userRepository.findByEmail(username);
                if (userOpt.isPresent()) {
                    AppUser user = userOpt.get();

                    // Use role from token or fallback to database
                    String userRole = (role != null) ? role : user.getRole();

                    // Ensure role starts with ROLE_ for Spring Security
                    if (userRole != null && !userRole.startsWith("ROLE_")) {
                        userRole = "ROLE_" + userRole;
                    }

                    UsernamePasswordAuthenticationToken authentication =
                            new UsernamePasswordAuthenticationToken(user, null,
                                    Collections.singletonList(new SimpleGrantedAuthority(userRole)));

                    SecurityContextHolder.getContext().setAuthentication(authentication);

                    System.out.println("=== JWT AUTH SUCCESS ===");
                    System.out.println("User: " + username);
                    System.out.println("Role: " + userRole);
                    System.out.println("Request: " + request.getRequestURI());
                    System.out.println("========================");
                }
            }
        } catch (Exception e) {
            System.out.println("JWT Filter Error: " + e.getMessage());
        }

        filterChain.doFilter(request, response);
    }

    private String parseJwt(HttpServletRequest request) {
        String headerAuth = request.getHeader("Authorization");
        if (StringUtils.hasText(headerAuth) && headerAuth.startsWith("Bearer ")) {
            return headerAuth.substring(7);
        }
        return null;
    }
}