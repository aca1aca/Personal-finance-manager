package com.eFinanceGroup10.eFinance.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record SavingsGoalRequest(BigDecimal targetAmount, LocalDate deadline, String walletName) {}
