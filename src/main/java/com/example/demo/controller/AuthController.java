package com.example.demo.controller;

import com.example.demo.dto.AuthRequest;
import com.example.demo.dto.AuthResponse;
import com.example.demo.dto.RegistrationRequest;
import com.example.demo.dto.RegistrationResponse;
import com.example.demo.entity.User;
import com.example.demo.repository.UserRepository;
import com.example.demo.security.JwtService;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;
    private final UserRepository userRepository;

    public AuthController(AuthenticationManager authenticationManager,
            JwtService jwtService,
            PasswordEncoder passwordEncoder,
            UserRepository userRepository) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.passwordEncoder = passwordEncoder;
        this.userRepository = userRepository;
    }

    // Optional: register endpoint to create a new account with password
    @PostMapping("/register")
    public ResponseEntity<RegistrationResponse> register(@RequestBody RegistrationRequest request) {
        log.info("Registration request received for username: {}", request.getUsername());
        
        // 1. Derive username
        String username = (request.getUsername() != null && !request.getUsername().isBlank())
                ? request.getUsername()
                : "User name is mandatory field";

        // 2. Check if username already exists
        if (userRepository.findByUsername(username).isPresent()) {
            log.warn("Registration failed: username already exists: {}", username);
            return ResponseEntity
                    .status(HttpStatus.CONFLICT)
                    .body(new RegistrationResponse("Username already taken", null));
        }

        // 3. Create and save User (NOT Account)
        User user = new User();
        user.setUsername(username);
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setRole("ROLE_USER"); // or from request if you support different roles

        userRepository.save(user);
        log.info("User registered successfully: username={}, userId={}", username, user.getId());

        // 4. Load UserDetails and issue token
        UserDetails userDetails =
                org.springframework.security.core.userdetails.User
                        .withUsername(user.getUsername())
                        .password(user.getPasswordHash())
                        .authorities(user.getRole())
                        .build();

        String token = jwtService.generateToken(userDetails);
        log.debug("JWT token generated for new user: {}", username);

        RegistrationResponse response = new RegistrationResponse("User registered successfully", token);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }


    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody AuthRequest request) {
        log.info("Login attempt for username: {}", request.getUsername());
        
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getUsername(),
                            request.getPassword()
                    )
            );

            // principal is your CustomUserDetails (implements UserDetails)
            UserDetails userDetails = (UserDetails) authentication.getPrincipal();

            String token = jwtService.generateToken(userDetails);
            log.info("Login successful for username: {}", request.getUsername());
            return ResponseEntity.ok(new AuthResponse(token, "Login successful"));
        } catch (Exception e) {
            log.error("Login failed for username: {}, error: {}", request.getUsername(), e.getMessage());
            throw e;
        }
    }
}
