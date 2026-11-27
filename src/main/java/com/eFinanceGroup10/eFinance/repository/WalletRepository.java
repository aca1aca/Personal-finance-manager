package com.eFinanceGroup10.eFinance.repository;

import com.eFinanceGroup10.eFinance.model.Wallet;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface WalletRepository extends JpaRepository<Wallet, Long> {

    List<Wallet> findAllByUserId(Long userId);

    Optional<Wallet> findByNameAndUserId(String name, Long userId);

    /** Sum of all regular users' wallets, converted to EUR. */
    @Query(value = "SELECT SUM(ROUND(w.CURRENT_BALANCE * c.RATE_TO_EUR, 2)) FROM WALLETS w " +
            "JOIN CURRENCIES c ON w.CURRENCY_ID = c.ID JOIN USERS u ON w.USER_ID = u.ID " +
            "WHERE u.ROLE = 'USER'", nativeQuery = true)
    Optional<BigDecimal> sumAllBalancesInEur();

    /** Sum of wallets (in EUR) of users active since the given time. */
    @Query(value = "SELECT SUM(ROUND(w.CURRENT_BALANCE * c.RATE_TO_EUR, 2)) FROM WALLETS w " +
            "JOIN CURRENCIES c ON w.CURRENCY_ID = c.ID JOIN USERS u ON w.USER_ID = u.ID " +
            "WHERE u.ROLE = 'USER' AND u.LAST_ACTIVE >= :since", nativeQuery = true)
    Optional<BigDecimal> sumActiveBalancesInEur(@Param("since") LocalDateTime since);
}
