package com.eFinanceGroup10.eFinance.dto;

import java.time.LocalDate;

/** Both dates are inclusive. */
public record StatisticsRequest(LocalDate from, LocalDate to, String walletName) {}
