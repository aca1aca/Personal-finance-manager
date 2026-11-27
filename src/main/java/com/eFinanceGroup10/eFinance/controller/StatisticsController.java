package com.eFinanceGroup10.eFinance.controller;

import com.eFinanceGroup10.eFinance.dto.ApiResponse;
import com.eFinanceGroup10.eFinance.dto.StatisticsRequest;
import com.eFinanceGroup10.eFinance.dto.TransactionResponse;
import com.eFinanceGroup10.eFinance.dto.UserPrincipal;
import com.eFinanceGroup10.eFinance.model.Wallet;
import com.eFinanceGroup10.eFinance.repository.TransactionRepository;
import com.eFinanceGroup10.eFinance.repository.WalletRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

/**
 * Returns a wallet's transactions for a period. Totals, the per-category breakdown and
 * the top 10 expenses are calculated by the frontend from this list.
 */
@RestController
@PreAuthorize("hasAuthority('USER')")
@RequestMapping("/api/user/statistics")
public class StatisticsController {

    private final WalletRepository walletRepository;
    private final TransactionRepository transactionRepository;

    public StatisticsController(WalletRepository walletRepository, TransactionRepository transactionRepository) {
        this.walletRepository = walletRepository;
        this.transactionRepository = transactionRepository;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<List<TransactionResponse>>> getStatistics(@RequestBody StatisticsRequest request,
                                                                               @AuthenticationPrincipal UserPrincipal user) {
        if (request.from() == null || request.to() == null) {
            return new ResponseEntity<>(ApiResponse.error("Both dates are required"), HttpStatus.BAD_REQUEST);
        }
        Optional<Wallet> wallet = walletRepository.findByNameAndUserId(request.walletName(), user.getId());
        if (wallet.isEmpty()) {
            return new ResponseEntity<>(ApiResponse.error("Wallet not found"), HttpStatus.NOT_FOUND);
        }
        List<TransactionResponse> transactions = transactionRepository
                .findByWalletAndPeriod(wallet.get().getId(), request.from(), request.to()).stream()
                .map(TransactionResponse::of).toList();
        return ResponseEntity.ok(ApiResponse.ok("OK", transactions));
    }
}
