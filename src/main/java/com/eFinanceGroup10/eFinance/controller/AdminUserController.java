package com.eFinanceGroup10.eFinance.controller;

import com.eFinanceGroup10.eFinance.dto.ApiResponse;
import com.eFinanceGroup10.eFinance.dto.TransactionResponse;
import com.eFinanceGroup10.eFinance.dto.UserResponse;
import com.eFinanceGroup10.eFinance.model.Role;
import com.eFinanceGroup10.eFinance.model.User;
import com.eFinanceGroup10.eFinance.repository.TransactionRepository;
import com.eFinanceGroup10.eFinance.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@PreAuthorize("hasAuthority('ADMIN')")
@RequestMapping("/api/admin/users")
public class AdminUserController {

    private final UserRepository userRepository;
    private final TransactionRepository transactionRepository;

    public AdminUserController(UserRepository userRepository, TransactionRepository transactionRepository) {
        this.userRepository = userRepository;
        this.transactionRepository = transactionRepository;
    }

    /** All regular users (administrators are not listed). */
    @GetMapping
    public ResponseEntity<ApiResponse<List<UserResponse>>> getUsers() {
        return ResponseEntity.ok(ApiResponse.ok("OK",
                userRepository.findAllByRole(Role.USER).stream().map(UserResponse::of).toList()));
    }

    @PutMapping("/{id}/block")
    public ResponseEntity<ApiResponse<Void>> block(@PathVariable Long id) {
        Optional<User> found = userRepository.findById(id);
        if (found.isEmpty()) {
            return new ResponseEntity<>(ApiResponse.error("User not found"), HttpStatus.NOT_FOUND);
        }
        User user = found.get();
        if (user.getRole() == Role.ADMIN) {
            return new ResponseEntity<>(ApiResponse.error("An administrator cannot be blocked"), HttpStatus.BAD_REQUEST);
        }
        user.setBlocked(true);
        userRepository.save(user);
        return ResponseEntity.ok(ApiResponse.ok("User blocked", null));
    }

    @PutMapping("/{id}/unblock")
    public ResponseEntity<ApiResponse<Void>> unblock(@PathVariable Long id) {
        Optional<User> found = userRepository.findById(id);
        if (found.isEmpty()) {
            return new ResponseEntity<>(ApiResponse.error("User not found"), HttpStatus.NOT_FOUND);
        }
        User user = found.get();
        user.setBlocked(false);
        userRepository.save(user);
        return ResponseEntity.ok(ApiResponse.ok("User unblocked", null));
    }

    @GetMapping("/{id}/transactions")
    public ResponseEntity<ApiResponse<List<TransactionResponse>>> getUserTransactions(@PathVariable Long id) {
        if (!userRepository.existsById(id)) {
            return new ResponseEntity<>(ApiResponse.error("User not found"), HttpStatus.NOT_FOUND);
        }
        return ResponseEntity.ok(ApiResponse.ok("OK",
                transactionRepository.findAllByUserId(id).stream().map(TransactionResponse::of).toList()));
    }

    /** Saves the internal admin note for a user (plain text body). */
    @PutMapping("/{id}/note")
    public ResponseEntity<ApiResponse<Void>> saveNote(@PathVariable Long id, @RequestBody(required = false) String note) {
        Optional<User> found = userRepository.findById(id);
        if (found.isEmpty()) {
            return new ResponseEntity<>(ApiResponse.error("User not found"), HttpStatus.NOT_FOUND);
        }
        User user = found.get();
        user.setAdminNote(note);
        userRepository.save(user);
        return ResponseEntity.ok(ApiResponse.ok("Note saved", null));
    }
}
