package com.eFinanceGroup10.eFinance.service;

import com.eFinanceGroup10.eFinance.model.Transaction;
import com.eFinanceGroup10.eFinance.model.Wallet;
import com.eFinanceGroup10.eFinance.repository.TransactionRepository;
import com.eFinanceGroup10.eFinance.repository.WalletRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

/**
 * Every minute, books the recurring transactions whose next payment date has arrived.
 * Kept in a separate service because the controllers are protected with @PreAuthorize,
 * and a scheduled job runs without a logged-in user.
 */
@Service
public class RecurringTransactionService {

    private final TransactionRepository transactionRepository;
    private final WalletRepository walletRepository;

    public RecurringTransactionService(TransactionRepository transactionRepository, WalletRepository walletRepository) {
        this.transactionRepository = transactionRepository;
        this.walletRepository = walletRepository;
    }

    @Scheduled(fixedRate = 60000)
    @Transactional
    public void processDueTransactions() {
        LocalDate today = LocalDate.now();
        List<Transaction> due = transactionRepository.findDueRecurring(today);

        for (Transaction original : due) {
            // Past the end date: just stop repeating.
            if (original.getRecurringEndDate() != null && original.getRecurringEndDate().isBefore(today)) {
                original.setRecurring(false);
                transactionRepository.save(original);
                continue;
            }

            // The new occurrence carries the recurrence forward; the original becomes a plain transaction.
            Transaction next = original.nextOccurrence(today);
            Wallet wallet = next.getWallet();
            wallet.setCurrentBalance(wallet.getCurrentBalance().add(next.getAmount()));
            walletRepository.save(wallet);
            transactionRepository.save(next);

            original.setRecurring(false);
            transactionRepository.save(original);
        }
    }
}
