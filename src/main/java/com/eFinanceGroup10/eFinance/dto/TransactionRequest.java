package com.eFinanceGroup10.eFinance.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

/** A new income or expense. The amount is negative for expenses. */
public record TransactionRequest(Long walletId, String name, BigDecimal amount, LocalDate date, String categoryName) {}
