package com.eFinanceGroup10.eFinance.controller;

import com.eFinanceGroup10.eFinance.dto.ApiResponse;
import com.eFinanceGroup10.eFinance.dto.MonitorRequest;
import com.eFinanceGroup10.eFinance.dto.TransactionResponse;
import com.eFinanceGroup10.eFinance.dto.UserResponse;
import com.eFinanceGroup10.eFinance.model.Role;
import com.eFinanceGroup10.eFinance.model.Transaction;
import com.eFinanceGroup10.eFinance.model.TransactionType;
import com.eFinanceGroup10.eFinance.model.User;
import com.eFinanceGroup10.eFinance.repository.TransactionRepository;
import com.eFinanceGroup10.eFinance.repository.UserRepository;
import com.eFinanceGroup10.eFinance.repository.WalletRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

@RestController
@PreAuthorize("hasAuthority('ADMIN')")
@RequestMapping("/api/admin/dashboard")
public class AdminDashboardController {

    private final UserRepository userRepository;
    private final TransactionRepository transactionRepository;
    private final WalletRepository walletRepository;

    public AdminDashboardController(UserRepository userRepository, TransactionRepository transactionRepository,
                                    WalletRepository walletRepository) {
        this.userRepository = userRepository;
        this.transactionRepository = transactionRepository;
        this.walletRepository = walletRepository;
    }

    /** Sum of all users' wallets in EUR. */
    @GetMapping("/total-balance")
    public ResponseEntity<ApiResponse<BigDecimal>> getTotalBalance() {
        return ResponseEntity.ok(ApiResponse.ok("OK", walletRepository.sumAllBalancesInEur().orElse(BigDecimal.ZERO)));
    }

    /** Number of registered users (administrators excluded). */
    @GetMapping("/user-count")
    public ResponseEntity<ApiResponse<Long>> getUserCount() {
        return ResponseEntity.ok(ApiResponse.ok("OK", userRepository.countByRole(Role.USER)));
    }

    /** Users who logged in during the last month. */
    @GetMapping("/active-users")
    public ResponseEntity<ApiResponse<List<UserResponse>>> getActiveUsers() {
        List<UserResponse> active = userRepository.findAllByRoleAndLastActiveAfter(Role.USER, monthAgo()).stream()
                .map(UserResponse::of).toList();
        return ResponseEntity.ok(ApiResponse.ok("OK", active));
    }

    /** Average total balance (in EUR) per active user. */
    @GetMapping("/average-balance")
    public ResponseEntity<ApiResponse<BigDecimal>> getAverageBalance() {
        List<User> active = userRepository.findAllByRoleAndLastActiveAfter(Role.USER, monthAgo());
        if (active.isEmpty()) {
            return ResponseEntity.ok(ApiResponse.ok("No active users", BigDecimal.ZERO));
        }
        BigDecimal sum = walletRepository.sumActiveBalancesInEur(monthAgo()).orElse(BigDecimal.ZERO);
        return ResponseEntity.ok(ApiResponse.ok("OK", sum.divide(BigDecimal.valueOf(active.size()), 2, RoundingMode.HALF_UP)));
    }

    /** The 10 largest transactions created in the last month. */
    @GetMapping("/top-month")
    public ResponseEntity<ApiResponse<List<TransactionResponse>>> getTopOfMonth() {
        return ResponseEntity.ok(ApiResponse.ok("OK", largestSince(monthAgo())));
    }

    /** The 10 largest transactions created in the last two minutes (for live testing). */
    @GetMapping("/top-recent")
    public ResponseEntity<ApiResponse<List<TransactionResponse>>> getTopRecent() {
        return ResponseEntity.ok(ApiResponse.ok("OK", largestSince(LocalDateTime.now().minusMinutes(2))));
    }

    /**
     * Transaction monitoring with optional, combinable filters (user, category, date, type)
     * and sorting (DATE newest first, AMOUNT largest first, CATEGORY alphabetical).
     */
    @PostMapping("/monitor")
    public ResponseEntity<ApiResponse<List<TransactionResponse>>> monitor(@RequestBody MonitorRequest request) {
        TransactionType type = CategoryController.parseType(request.type());   // null = all types
        String sortBy = request.sortBy() == null ? "DATE" : request.sortBy().trim().toUpperCase();

        List<Transaction> filtered = transactionRepository.findAll().stream()
                .filter(t -> request.userId() == null || request.userId().equals(t.getWallet().getUser().getId()))
                .filter(t -> request.categoryId() == null
                        || (t.getCategory() != null && request.categoryId().equals(t.getCategory().getId())))
                .filter(t -> request.date() == null || request.date().equals(t.getTransactionDate()))
                .filter(t -> type == null || t.getType() == type)
                .toList();

        Comparator<TransactionResponse> order = switch (sortBy) {
            case "AMOUNT" -> Comparator.comparing((TransactionResponse r) -> r.amount().abs()).reversed();
            case "CATEGORY" -> Comparator.comparing((TransactionResponse r) -> r.category() == null ? "" : r.category(),
                    String.CASE_INSENSITIVE_ORDER);
            default -> Comparator.comparing(TransactionResponse::date, Comparator.nullsLast(Comparator.reverseOrder()));
        };
        return ResponseEntity.ok(ApiResponse.ok("OK",
                filtered.stream().map(TransactionResponse::of).sorted(order).toList()));
    }

    private List<TransactionResponse> largestSince(LocalDateTime since) {
        return transactionRepository.findLargestSince(since, PageRequest.of(0, 10)).getContent().stream()
                .map(TransactionResponse::of).toList();
    }

    private static LocalDateTime monthAgo() {
        return LocalDateTime.now().minusMonths(1);
    }
}
