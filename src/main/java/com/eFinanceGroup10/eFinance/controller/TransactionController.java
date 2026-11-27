package com.eFinanceGroup10.eFinance.controller;

import com.eFinanceGroup10.eFinance.dto.*;
import com.eFinanceGroup10.eFinance.model.*;
import com.eFinanceGroup10.eFinance.repository.CategoryRepository;
import com.eFinanceGroup10.eFinance.repository.TransactionRepository;
import com.eFinanceGroup10.eFinance.repository.WalletRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@RestController
@PreAuthorize("hasAuthority('USER')")
@RequestMapping("/api/user/transactions")
public class TransactionController {

    private static final String DEFAULT_TRANSFER_CATEGORY = "Miscellaneous";

    private final WalletRepository walletRepository;
    private final TransactionRepository transactionRepository;
    private final CategoryRepository categoryRepository;

    public TransactionController(WalletRepository walletRepository, TransactionRepository transactionRepository,
                                 CategoryRepository categoryRepository) {
        this.walletRepository = walletRepository;
        this.transactionRepository = transactionRepository;
        this.categoryRepository = categoryRepository;
    }

    /** Records an income (positive amount) or an expense (negative amount) in one of the user's wallets. */
    @PostMapping
    @Transactional
    public ResponseEntity<ApiResponse<TransactionResponse>> create(@RequestBody TransactionRequest request,
                                                                   @AuthenticationPrincipal UserPrincipal user) {
        if (request.walletId() == null || request.amount() == null || request.categoryName() == null) {
            return badRequest("Wallet, amount and category are required");
        }
        Optional<Wallet> found = findOwnedWallet(request.walletId(), user);
        if (found.isEmpty()) {
            return new ResponseEntity<>(ApiResponse.error("Wallet not found"), HttpStatus.NOT_FOUND);
        }
        Wallet wallet = found.get();
        if (wallet.isArchived()) {
            return badRequest("The wallet is archived");
        }
        Category category = findCategory(request.categoryName(), user);
        if (category == null) {
            return badRequest("Unknown category");
        }

        Transaction transaction = new Transaction();
        transaction.setName(request.name());
        transaction.setAmount(request.amount());
        transaction.setType(request.amount().signum() < 0 ? TransactionType.EXPENSE : TransactionType.INCOME);
        transaction.setTransactionDate(request.date() != null ? request.date() : LocalDate.now());
        transaction.setCategory(category);
        transaction.setWallet(wallet);
        transaction.setRecurring(false);

        wallet.setCurrentBalance(wallet.getCurrentBalance().add(request.amount()));
        walletRepository.save(wallet);
        Transaction saved = transactionRepository.save(transaction);

        return new ResponseEntity<>(ApiResponse.ok("Transaction added", TransactionResponse.of(saved)), HttpStatus.CREATED);
    }

    /**
     * Moves money between two of the user's wallets. The amount is in the source wallet's currency
     * and is converted through EUR when the currencies differ. Two linked transactions are created.
     */
    @PostMapping("/transfer")
    @Transactional
    public ResponseEntity<ApiResponse<Void>> transfer(@RequestBody TransferRequest request,
                                                      @AuthenticationPrincipal UserPrincipal user) {
        if (request.fromWalletId() == null || request.toWalletId() == null || request.amount() == null) {
            return badRequest("Source wallet, target wallet and amount are required");
        }
        if (request.amount().signum() <= 0) {
            return badRequest("The amount must be greater than zero");
        }
        if (request.fromWalletId().equals(request.toWalletId())) {
            return badRequest("You cannot transfer to the same wallet");
        }

        String categoryName = request.categoryName() != null ? request.categoryName() : DEFAULT_TRANSFER_CATEGORY;
        Category category = findCategory(categoryName, user);
        Optional<Wallet> fromFound = findOwnedWallet(request.fromWalletId(), user);
        Optional<Wallet> toFound = findOwnedWallet(request.toWalletId(), user);
        if (category == null || fromFound.isEmpty() || toFound.isEmpty()) {
            return new ResponseEntity<>(ApiResponse.error("Wallet or category not found"), HttpStatus.NOT_FOUND);
        }
        Wallet from = fromFound.get();
        Wallet to = toFound.get();
        if (from.isArchived() || to.isArchived()) {
            return badRequest("The wallet is archived");
        }
        if (from.getCurrentBalance().compareTo(request.amount()) < 0) {
            return badRequest("Insufficient funds in the wallet");
        }

        // Convert through EUR: amount * rate(from) / rate(to)
        BigDecimal received = request.amount()
                .multiply(from.getCurrency().getRateToEur())
                .divide(to.getCurrency().getRateToEur(), 2, RoundingMode.HALF_UP);

        from.setCurrentBalance(from.getCurrentBalance().subtract(request.amount()));
        to.setCurrentBalance(to.getCurrentBalance().add(received));

        Transaction incoming = new Transaction();
        incoming.setName("Received from: " + from.getName());
        incoming.setAmount(received);
        incoming.setType(TransactionType.INCOME);
        incoming.setTransactionDate(LocalDate.now());
        incoming.setCategory(category);
        incoming.setWallet(to);

        Transaction outgoing = new Transaction();
        outgoing.setName("Transferred to: " + to.getName());
        outgoing.setAmount(request.amount().negate());
        outgoing.setType(TransactionType.EXPENSE);
        outgoing.setTransactionDate(LocalDate.now());
        outgoing.setCategory(category);
        outgoing.setWallet(from);

        outgoing.setLinkedTransaction(transactionRepository.save(incoming));
        transactionRepository.save(outgoing);
        walletRepository.save(from);
        walletRepository.save(to);

        return new ResponseEntity<>(ApiResponse.ok("Transfer completed", null), HttpStatus.CREATED);
    }

    /** Paged list of the user's transactions for TODAY, the last WEEK, or a date RANGE. */
    @PostMapping("/search")
    public ResponseEntity<Page<TransactionResponse>> search(@RequestBody TransactionSearchRequest request,
                                                            @AuthenticationPrincipal UserPrincipal user) {
        if (request.period() == null || request.date() == null) {
            return ResponseEntity.badRequest().build();
        }
        LocalDate start;
        LocalDate end;
        switch (request.period().toUpperCase()) {
            case "TODAY" -> {
                start = request.date();
                end = request.date();
            }
            case "WEEK" -> {
                start = request.date().minusDays(7);
                end = request.date();
            }
            case "RANGE" -> {
                if (request.dateTo() == null) {
                    return ResponseEntity.badRequest().build();
                }
                start = request.date();
                end = request.dateTo();
            }
            default -> {
                return ResponseEntity.badRequest().build();
            }
        }
        int page = request.page() != null ? request.page() : 0;
        int size = request.size() != null ? request.size() : 10;
        Page<TransactionResponse> result = transactionRepository
                .findByUserAndDateBetween(start, end, user.getId(), PageRequest.of(page, size))
                .map(TransactionResponse::of);
        return ResponseEntity.ok(result);
    }

    /** Makes a transaction recurring (or changes its frequency / end date). */
    @PutMapping("/{id}/recurrence")
    public ResponseEntity<ApiResponse<Void>> makeRecurring(@PathVariable Long id, @RequestBody RecurrenceRequest request,
                                                           @AuthenticationPrincipal UserPrincipal user) {
        Optional<Transaction> found = findOwnedTransaction(id, user);
        if (found.isEmpty()) {
            return new ResponseEntity<>(ApiResponse.error("Transaction not found"), HttpStatus.NOT_FOUND);
        }
        Frequency frequency = Frequency.parse(request.frequency());
        if (frequency == null) {
            return badRequest("Frequency must be DAILY, WEEKLY or MONTHLY");
        }

        Transaction transaction = found.get();
        transaction.setRecurring(true);
        transaction.setFrequency(frequency);
        transaction.setRecurringStartDate(transaction.getTransactionDate());
        transaction.setRecurringEndDate(request.endDate());
        transaction.setNextPaymentDate(frequency.next(LocalDate.now()));
        transactionRepository.save(transaction);

        return ResponseEntity.ok(ApiResponse.ok("The transaction is now recurring", null));
    }

    @PutMapping("/{id}/stop-recurrence")
    public ResponseEntity<ApiResponse<Void>> stopRecurring(@PathVariable Long id, @AuthenticationPrincipal UserPrincipal user) {
        Optional<Transaction> found = findOwnedTransaction(id, user);
        if (found.isEmpty()) {
            return new ResponseEntity<>(ApiResponse.error("Transaction not found"), HttpStatus.NOT_FOUND);
        }
        Transaction transaction = found.get();
        transaction.setRecurring(false);
        transactionRepository.save(transaction);
        return ResponseEntity.ok(ApiResponse.ok("Recurrence stopped", null));
    }

    private Optional<Wallet> findOwnedWallet(Long id, UserPrincipal user) {
        return walletRepository.findById(id).filter(w -> w.isOwnedBy(user.getId()));
    }

    private Optional<Transaction> findOwnedTransaction(Long id, UserPrincipal user) {
        return transactionRepository.findById(id).filter(t -> t.getWallet().isOwnedBy(user.getId()));
    }

    /** Prefers the user's own category when a global one has the same name. */
    private Category findCategory(String name, UserPrincipal user) {
        List<Category> matches = categoryRepository.findAvailableByName(name, user.getId());
        return matches.stream().filter(c -> !c.isGlobal()).findFirst()
                .orElse(matches.isEmpty() ? null : matches.get(0));
    }

    private static <T> ResponseEntity<ApiResponse<T>> badRequest(String message) {
        return new ResponseEntity<>(ApiResponse.error(message), HttpStatus.BAD_REQUEST);
    }
}
