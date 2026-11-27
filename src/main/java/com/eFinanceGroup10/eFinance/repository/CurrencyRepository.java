package com.eFinanceGroup10.eFinance.repository;

import com.eFinanceGroup10.eFinance.model.Currency;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CurrencyRepository extends JpaRepository<Currency, Long> {

    Optional<Currency> findByCode(String code);
}
