package com.eFinanceGroup10.eFinance.repository;

import com.eFinanceGroup10.eFinance.model.Transaction;
import com.eFinanceGroup10.eFinance.model.Wallet;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    @Query("SELECT t FROM Transaction t WHERE t.wallet.user.id = :userId ORDER BY t.transactionDate DESC")
    List<Transaction> findAllByUserId(@Param("userId") Long userId);

    List<Transaction> findAllByWallet(Wallet wallet);

    List<Transaction> findAllByWalletOrderByTransactionDateDescIdDesc(Wallet wallet);

    /** Transactions (from any wallet) whose transfer counterpart lives in the given wallet. */
    @Query("SELECT t FROM Transaction t WHERE t.linkedTransaction.wallet.id = :walletId")
    List<Transaction> findLinkedToWallet(@Param("walletId") Long walletId);

    @Query("SELECT t FROM Transaction t WHERE t.transactionDate BETWEEN :start AND :end AND t.wallet.user.id = :userId " +
            "ORDER BY t.transactionDate DESC, t.id DESC")
    Page<Transaction> findByUserAndDateBetween(@Param("start") LocalDate start, @Param("end") LocalDate end,
                                               @Param("userId") Long userId, Pageable pageable);

    /** Recurring transactions whose next payment is due. */
    @Query("SELECT t FROM Transaction t WHERE t.recurring = true AND t.nextPaymentDate <= :today")
    List<Transaction> findDueRecurring(@Param("today") LocalDate today);

    @Query("SELECT t FROM Transaction t WHERE t.wallet.id = :walletId AND t.transactionDate >= :from AND t.transactionDate <= :to")
    List<Transaction> findByWalletAndPeriod(@Param("walletId") Long walletId, @Param("from") LocalDate from, @Param("to") LocalDate to);

    /** Number of transactions per active predefined category. */
    @Query("SELECT t.category.name, COUNT(t) FROM Transaction t WHERE t.category.predefined = true GROUP BY t.category.name")
    List<Object[]> countByPredefinedCategory();

    /** Largest transactions (by absolute amount) created since the given time. */
    @Query(value = "SELECT * FROM TRANSACTIONS t WHERE t.CREATED_AT >= :since ORDER BY ABS(t.AMOUNT) DESC", nativeQuery = true)
    Page<Transaction> findLargestSince(@Param("since") LocalDateTime since, Pageable pageable);
}
