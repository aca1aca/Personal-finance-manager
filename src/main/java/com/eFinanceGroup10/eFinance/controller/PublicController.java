package com.eFinanceGroup10.eFinance.controller;

import com.eFinanceGroup10.eFinance.dto.ApiResponse;
import com.eFinanceGroup10.eFinance.model.Role;
import com.eFinanceGroup10.eFinance.repository.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Endpoints available without logging in. */
@RestController
@RequestMapping("/api/public")
public class PublicController {

    private final UserRepository userRepository;

    public PublicController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @GetMapping("/user-count")
    public ResponseEntity<ApiResponse<Long>> getUserCount() {
        return ResponseEntity.ok(ApiResponse.ok("OK", userRepository.countByRole(Role.USER)));
    }
}
