package com.tradejournal.controller;


import com.tradejournal.dto.AuthResponse;
import com.tradejournal.dto.LoginRequest;
import com.tradejournal.dto.RegisterRequest;
import com.tradejournal.model.User;
import com.tradejournal.repository.UserRepository;
import com.tradejournal.security.JwtUtil;
import com.tradejournal.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
//@CrossOrigin(origins = "http://localhost:3000")
public class AuthController {

    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);

    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<AuthResponse<String>> login(@RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @PostMapping("/register")
    public ResponseEntity<AuthResponse<String>> register(@RequestBody RegisterRequest request) {
        logger.info("Registration attempt for user: {}", request.getUsername());
        if (userRepository.findByUsername(request.getUsername()).isPresent()) {
            logger.warn("Username already exists: {}", request.getUsername());
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(AuthResponse.error("Username already existed, please choose a different username or login."));
        }
        try {
            User user = User.builder()
                    .username(request.getUsername())
                    .password(passwordEncoder.encode(request.getPassword()))
                    .email(request.getEmail())
                    .build();
            userRepository.save(user);
            logger.info("User registered successfully: {}", request.getUsername());
            return ResponseEntity.ok(AuthResponse.success("User registered successfully", "User registered successfully, please login."));
        } catch (Exception e) {
            logger.error("Unexpected error during registration for user: {}", request.getUsername(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(AuthResponse.error("An unexpected error occurred during registration. Please try again later."));
        }
    }
}