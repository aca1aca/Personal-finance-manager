package com.eFinanceGroup10.eFinance.controller;

import com.eFinanceGroup10.eFinance.dto.ApiResponse;
import com.eFinanceGroup10.eFinance.dto.SavingsGoalRequest;
import com.eFinanceGroup10.eFinance.dto.SavingsGoalResponse;
import com.eFinanceGroup10.eFinance.dto.UserPrincipal;
import com.eFinanceGroup10.eFinance.model.SavingsGoal;
import com.eFinanceGroup10.eFinance.model.Wallet;
import com.eFinanceGroup10.eFinance.repository.SavingsGoalRepository;
import com.eFinanceGroup10.eFinance.repository.WalletRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@PreAuthorize("hasAuthority('USER')")
@RequestMapping("/api/user/savings-goals")
public class SavingsGoalController {

    private final WalletRepository walletRepository;
    private final SavingsGoalRepository savingsGoalRepository;

    public SavingsGoalController(WalletRepository walletRepository, SavingsGoalRepository savingsGoalRepository) {
        this.walletRepository = walletRepository;
        this.savingsGoalRepository = savingsGoalRepository;
    }

    /** All of the user's savings goals, with each wallet's current balance. */
    @GetMapping
    public ResponseEntity<ApiResponse<List<SavingsGoalResponse>>> getGoals(@AuthenticationPrincipal UserPrincipal user) {
        List<SavingsGoalResponse> goals = walletRepository.findAllByUserId(user.getId()).stream()
                .filter(w -> w.getSavingsGoal() != null)
                .map(w -> SavingsGoalResponse.of(w.getSavingsGoal(), w))
                .toList();
        return ResponseEntity.ok(ApiResponse.ok("OK", goals));
    }

    /** Sets the savings goal for a wallet; if the wallet already has one, it is updated. */
    @PostMapping
    @Transactional
    public ResponseEntity<ApiResponse<SavingsGoalResponse>> saveGoal(@RequestBody SavingsGoalRequest request,
                                                                     @AuthenticationPrincipal UserPrincipal user) {
        if (request.targetAmount() == null || request.deadline() == null || request.walletName() == null) {
            return new ResponseEntity<>(ApiResponse.error("Target amount, deadline and wallet are required"), HttpStatus.BAD_REQUEST);
        }
        if (request.targetAmount().signum() <= 0) {
            return new ResponseEntity<>(ApiResponse.error("The target amount must be greater than zero"), HttpStatus.BAD_REQUEST);
        }
        Optional<Wallet> found = walletRepository.findByNameAndUserId(request.walletName(), user.getId());
        if (found.isEmpty()) {
            return new ResponseEntity<>(ApiResponse.error("Wallet not found"), HttpStatus.NOT_FOUND);
        }
        Wallet wallet = found.get();

        SavingsGoal goal = wallet.getSavingsGoal() != null ? wallet.getSavingsGoal() : new SavingsGoal();
        goal.setTargetAmount(request.targetAmount());
        goal.setDeadline(request.deadline());
        goal.setWallet(wallet);
        SavingsGoal saved = savingsGoalRepository.save(goal);

        // The wallet owns the relationship (savings_goal_id column).
        wallet.setSavings(true);
        wallet.setSavingsGoal(saved);
        walletRepository.save(wallet);

        return ResponseEntity.ok(ApiResponse.ok("Savings goal saved", SavingsGoalResponse.of(saved, wallet)));
    }

    /** Removes the goal; the wallet and its money stay, but it is no longer a savings wallet. */
    @DeleteMapping("/{walletId}")
    @Transactional
    public ResponseEntity<ApiResponse<Void>> deleteGoal(@PathVariable Long walletId, @AuthenticationPrincipal UserPrincipal user) {
        Optional<Wallet> found = walletRepository.findById(walletId)
                .filter(w -> w.isOwnedBy(user.getId()) && w.getSavingsGoal() != null);
        if (found.isEmpty()) {
            return new ResponseEntity<>(ApiResponse.error("Savings goal not found"), HttpStatus.NOT_FOUND);
        }
        Wallet wallet = found.get();
        SavingsGoal goal = wallet.getSavingsGoal();
        wallet.setSavingsGoal(null);
        wallet.setSavings(false);
        goal.setWallet(null);
        walletRepository.saveAndFlush(wallet);
        savingsGoalRepository.delete(goal);
        return ResponseEntity.ok(ApiResponse.ok("Savings goal removed", null));
    }
}
