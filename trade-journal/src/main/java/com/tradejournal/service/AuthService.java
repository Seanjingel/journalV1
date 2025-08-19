package com.tradejournal.service;


import com.tradejournal.dto.AuthResponse;
import com.tradejournal.dto.LoginRequest;
import com.tradejournal.model.User;
import com.tradejournal.repository.UserRepository;
import com.tradejournal.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {
    private static final Logger logger = LoggerFactory.getLogger(AuthService.class);
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    private final UserRepository userRepository;

    public ResponseEntity<AuthResponse<String>> login(LoginRequest request) {
        logger.info("Login attempt for user: {}", request.getUsername());
        try {
            var userOpt = userRepository.findByUsername(request.getUsername());
            if (userOpt.isEmpty()) {
                logger.warn("User not found: {}", request.getUsername());
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(AuthResponse.error("User not found"));
            }
            User user = userOpt.get();
            logger.debug("User data found: id={}, username={}, email={}", user.getId(), user.getUsername(), user.getEmail());

            Authentication auth = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));
            String token = jwtUtil.generateToken(auth);
            logger.info("Login successful for user: {}", request.getUsername());
            return ResponseEntity.ok(AuthResponse.success("Login successful", token));
        } catch (BadCredentialsException e) {
            logger.warn("Invalid credentials for user: {}", request.getUsername());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(AuthResponse.error("Invalid username or password"));
        } catch (Exception e) {
            logger.error("Unexpected error during authentication for user: {}", request.getUsername(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(AuthResponse.error("An unexpected error occurred. Please try again later."));
        }
    }
}
