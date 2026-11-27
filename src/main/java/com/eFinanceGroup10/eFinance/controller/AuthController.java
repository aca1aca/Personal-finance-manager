package com.eFinanceGroup10.eFinance.controller;

import com.eFinanceGroup10.eFinance.dto.ApiResponse;
import com.eFinanceGroup10.eFinance.dto.LoginRequest;
import com.eFinanceGroup10.eFinance.dto.LoginResponse;
import com.eFinanceGroup10.eFinance.dto.RegisterRequest;
import com.eFinanceGroup10.eFinance.model.Role;
import com.eFinanceGroup10.eFinance.model.User;
import com.eFinanceGroup10.eFinance.repository.UserRepository;
import com.eFinanceGroup10.eFinance.util.JwtUtil;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final AuthenticationManager authenticationManager;

    public AuthController(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtUtil jwtUtil,
                          AuthenticationManager authenticationManager) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
        this.authenticationManager = authenticationManager;
    }

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<Void>> register(@RequestBody RegisterRequest request) {
        if (request.email() == null || request.password() == null || request.firstName() == null) {
            return new ResponseEntity<>(ApiResponse.error("First name, email and password are required"), HttpStatus.BAD_REQUEST);
        }
        if (userRepository.findByEmail(request.email()).isPresent()) {
            return new ResponseEntity<>(ApiResponse.error("A user with this email already exists"), HttpStatus.BAD_REQUEST);
        }

        User user = new User();
        user.setFirstName(request.firstName());
        user.setLastName(request.lastName());
        user.setEmail(request.email());
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setDateOfBirth(request.dateOfBirth());
        user.setRole(Role.USER);
        user.setRegistrationDate(LocalDate.now());
        user.setLastActive(LocalDateTime.now());
        userRepository.save(user);

        return ResponseEntity.ok(ApiResponse.ok("Registration successful", null));
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResponse>> login(@RequestBody LoginRequest request) {
        Authentication authentication;
        try {
            authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.email(), request.password()));
        } catch (LockedException e) {
            return new ResponseEntity<>(ApiResponse.error("Your account has been blocked"), HttpStatus.FORBIDDEN);
        } catch (AuthenticationException e) {
            return new ResponseEntity<>(ApiResponse.error("Wrong email or password"), HttpStatus.UNAUTHORIZED);
        }
        SecurityContextHolder.getContext().setAuthentication(authentication);

        User user = userRepository.findByEmail(request.email()).orElseThrow();
        user.setLastActive(LocalDateTime.now());
        userRepository.save(user);

        String token = jwtUtil.generateToken(user.getEmail(), user.getRole().name());
        return ResponseEntity.ok(ApiResponse.ok("Login successful", LoginResponse.of(user, token)));
    }
}
