package com.eFinanceGroup10.eFinance.dto;

import java.time.LocalDate;

/** period: TODAY, WEEK (last 7 days up to date) or RANGE (date..dateTo). */
public record TransactionSearchRequest(String period, LocalDate date, LocalDate dateTo, Integer page, Integer size) {}
