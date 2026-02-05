package com.smarttraffic.traffic_violation_system.controller;

import com.smarttraffic.traffic_violation_system.dto.AuthRequest;
import com.smarttraffic.traffic_violation_system.dto.AuthResponse;
import com.smarttraffic.traffic_violation_system.dto.RegisterRequest;
import com.smarttraffic.traffic_violation_system.entity.AppUser;
import com.smarttraffic.traffic_violation_system.service.UserService;
import com.smarttraffic.traffic_violation_system.config.JwtUtil;
import com.smarttraffic.traffic_violation_system.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserService userService;
    private final BCryptPasswordEncoder passwordEncoder;
    private final UserRepository userRepository;
    private final JwtUtil jwtUtil;

    public AuthController(UserService userService,
                          BCryptPasswordEncoder passwordEncoder,
                          UserRepository userRepository,
                          JwtUtil jwtUtil) {
        this.userService = userService;
        this.passwordEncoder = passwordEncoder;
        this.userRepository = userRepository;
        this.jwtUtil = jwtUtil;
    }

    @GetMapping("/current-user")
    public ResponseEntity<?> getCurrentUser(@AuthenticationPrincipal AppUser user) {
        if (user == null) {
            return ResponseEntity.status(401).body("Not authenticated");
        }
        return ResponseEntity.ok(Map.of(
                "email", user.getEmail(),
                "role", user.getRole(),
                "name", user.getName()
        ));
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest req) {
        try {
            AppUser saved = userService.register(req);
            return ResponseEntity.ok("User registered");
        } catch (RuntimeException ex) {
            return ResponseEntity.badRequest().body(ex.getMessage());
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody AuthRequest req) {
        Optional<AppUser> opt = userRepository.findByEmail(req.getEmail());
        if (opt.isEmpty()) return ResponseEntity.status(401).body("Invalid credentials");

        AppUser user = opt.get();
        if (!passwordEncoder.matches(req.getPassword(), user.getPasswordHash())) {
            return ResponseEntity.status(401).body("Invalid credentials");
        }

        // DEBUG: Log user details before token generation
        System.out.println("=== LOGIN DEBUG ===");
        System.out.println("User Email: " + user.getEmail());
        System.out.println("User Role from DB: " + user.getRole());
        System.out.println("===================");

        String token = jwtUtil.generateToken(user.getEmail(), user.getRole());
        return ResponseEntity.ok(new AuthResponse(token, user.getRole()));
    }

    // Add this method to your AuthController
    @GetMapping("/debug")
    public ResponseEntity<?> debugAuth(@AuthenticationPrincipal AppUser user, HttpServletRequest request) {
        Map<String, Object> debugInfo = new HashMap<>();

        // Request info
        debugInfo.put("requestURI", request.getRequestURI());
        debugInfo.put("method", request.getMethod());
        debugInfo.put("headers", Collections.list(request.getHeaderNames())
                .stream()
                .collect(Collectors.toMap(h -> h, request::getHeader)));

        // User info
        if (user != null) {
            debugInfo.put("authenticated", true);
            debugInfo.put("userEmail", user.getEmail());
            debugInfo.put("userRole", user.getRole());
        } else {
            debugInfo.put("authenticated", false);
            debugInfo.put("authentication", SecurityContextHolder.getContext().getAuthentication());
        }

        return ResponseEntity.ok(debugInfo);
    }
}

