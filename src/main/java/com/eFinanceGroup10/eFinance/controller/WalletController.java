package com.eFinanceGroup10.eFinance.controller;

import com.eFinanceGroup10.eFinance.dto.*;
import com.eFinanceGroup10.eFinance.model.Currency;
import com.eFinanceGroup10.eFinance.model.SavingsGoal;
import com.eFinanceGroup10.eFinance.model.Transaction;
import com.eFinanceGroup10.eFinance.model.Wallet;
import com.eFinanceGroup10.eFinance.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** The logged-in user's wallets. Every endpoint checks that the wallet belongs to the user. */
@RestController
@PreAuthorize("hasAuthority('USER')")
@RequestMapping("/api/user")
public class WalletController {

    private static final String NOT_FOUND = "Wallet not found";

    private final WalletRepository walletRepository;
    private final CurrencyRepository currencyRepository;
    private final UserRepository userRepository;
    private final TransactionRepository transactionRepository;
    private final SavingsGoalRepository savingsGoalRepository;

    public WalletController(WalletRepository walletRepository, CurrencyRepository currencyRepository,
                            UserRepository userRepository, TransactionRepository transactionRepository,
                            SavingsGoalRepository savingsGoalRepository) {
        this.walletRepository = walletRepository;
        this.currencyRepository = currencyRepository;
        this.userRepository = userRepository;
        this.transactionRepository = transactionRepository;
        this.savingsGoalRepository = savingsGoalRepository;
    }

    @GetMapping("/wallets")
    public ResponseEntity<ApiResponse<List<WalletResponse>>> getWallets(@AuthenticationPrincipal UserPrincipal user) {
        List<WalletResponse> wallets = walletRepository.findAllByUserId(user.getId()).stream()
                .map(WalletResponse::of).toList();
        return ResponseEntity.ok(ApiResponse.ok("OK", wallets));
    }

    @PostMapping("/wallets")
    public ResponseEntity<ApiResponse<WalletResponse>> createWallet(@RequestBody WalletRequest request,
                                                                    @AuthenticationPrincipal UserPrincipal user) {
        Optional<Currency> currency = request.currency() == null ? Optional.empty()
                : currencyRepository.findByCode(request.currency());
        if (request.name() == null || request.name().isBlank() || request.initialBalance() == null || currency.isEmpty()) {
            return new ResponseEntity<>(ApiResponse.error("Name, initial balance and currency are required"), HttpStatus.BAD_REQUEST);
        }

        Wallet wallet = new Wallet();
        wallet.setName(request.name().trim());
        wallet.setInitialBalance(request.initialBalance());
        wallet.setCurrentBalance(request.initialBalance());
        wallet.setCurrency(currency.get());
        wallet.setSavings(Boolean.TRUE.equals(request.savings()));
        wallet.setUser(userRepository.getReferenceById(user.getId()));
        wallet.setCreatedDate(LocalDate.now());
        wallet.setArchived(false);

        Wallet saved = walletRepository.save(wallet);
        return new ResponseEntity<>(ApiResponse.ok("Wallet created", WalletResponse.of(saved)), HttpStatus.CREATED);
    }

    /** Renames the wallet and/or changes its savings flag. */
    @PutMapping("/wallets/{id}")
    public ResponseEntity<ApiResponse<WalletResponse>> updateWallet(@PathVariable Long id, @RequestBody WalletRequest request,
                                                                    @AuthenticationPrincipal UserPrincipal user) {
        Optional<Wallet> found = findOwned(id, user);
        if (found.isEmpty()) {
            return new ResponseEntity<>(ApiResponse.error(NOT_FOUND), HttpStatus.NOT_FOUND);
        }
        Wallet wallet = found.get();
        if (request.name() != null && !request.name().isBlank()) {
            wallet.setName(request.name().trim());
        }
        if (request.savings() != null) {
            wallet.setSavings(request.savings());
        }
        return ResponseEntity.ok(ApiResponse.ok("Wallet updated", WalletResponse.of(walletRepository.save(wallet))));
    }

    @DeleteMapping("/wallets/{id}")
    @Transactional
    public ResponseEntity<ApiResponse<Void>> deleteWallet(@PathVariable Long id, @AuthenticationPrincipal UserPrincipal user) {
        Optional<Wallet> found = findOwned(id, user);
        if (found.isEmpty()) {
            return new ResponseEntity<>(ApiResponse.error(NOT_FOUND), HttpStatus.NOT_FOUND);
        }
        Wallet wallet = found.get();

        // Break transfer links in both directions first; otherwise the database refuses the delete,
        // or the cascade would also delete the matching transaction in the other wallet.
        List<Transaction> linked = new ArrayList<>(transactionRepository.findLinkedToWallet(id));
        linked.addAll(transactionRepository.findAllByWallet(wallet));
        for (Transaction t : linked) {
            if (t.getLinkedTransaction() != null) {
                t.setLinkedTransaction(null);
                transactionRepository.save(t);
            }
        }
        transactionRepository.flush();

        // A savings goal is deleted together with its wallet.
        SavingsGoal goal = wallet.getSavingsGoal();
        if (goal != null) {
            wallet.setSavingsGoal(null);
            walletRepository.saveAndFlush(wallet);
            savingsGoalRepository.delete(goal);
        }

        walletRepository.delete(wallet);
        return ResponseEntity.ok(ApiResponse.ok("Wallet deleted", null));
    }

    @GetMapping("/wallets/{id}")
    public ResponseEntity<ApiResponse<WalletResponse>> getWallet(@PathVariable Long id, @AuthenticationPrincipal UserPrincipal user) {
        return findOwned(id, user)
                .map(w -> ResponseEntity.ok(ApiResponse.ok("OK", WalletResponse.of(w))))
                .orElseGet(() -> new ResponseEntity<>(ApiResponse.error(NOT_FOUND), HttpStatus.NOT_FOUND));
    }

    @GetMapping("/wallets/{id}/transactions")
    public ResponseEntity<ApiResponse<List<TransactionResponse>>> getWalletTransactions(@PathVariable Long id,
                                                                                       @AuthenticationPrincipal UserPrincipal user) {
        Optional<Wallet> found = findOwned(id, user);
        if (found.isEmpty()) {
            return new ResponseEntity<>(ApiResponse.error(NOT_FOUND), HttpStatus.NOT_FOUND);
        }
        List<TransactionResponse> transactions = transactionRepository.findAllByWalletOrderByTransactionDateDescIdDesc(found.get()).stream()
                .map(TransactionResponse::of).toList();
        return ResponseEntity.ok(ApiResponse.ok("OK", transactions));
    }

    @PutMapping("/wallets/{id}/archive")
    public ResponseEntity<ApiResponse<WalletResponse>> archiveWallet(@PathVariable Long id, @AuthenticationPrincipal UserPrincipal user) {
        Optional<Wallet> found = findOwned(id, user);
        if (found.isEmpty()) {
            return new ResponseEntity<>(ApiResponse.error(NOT_FOUND), HttpStatus.NOT_FOUND);
        }
        Wallet wallet = found.get();
        wallet.setArchived(true);
        return ResponseEntity.ok(ApiResponse.ok("Wallet archived", WalletResponse.of(walletRepository.save(wallet))));
    }

    /** Currencies a wallet can be created in. */
    @GetMapping("/currencies")
    public ResponseEntity<ApiResponse<List<CurrencyDto>>> getCurrencies() {
        return ResponseEntity.ok(ApiResponse.ok("OK", currencyRepository.findAll().stream().map(CurrencyDto::of).toList()));
    }

    private Optional<Wallet> findOwned(Long id, UserPrincipal user) {
        return walletRepository.findById(id).filter(w -> w.isOwnedBy(user.getId()));
    }
}
