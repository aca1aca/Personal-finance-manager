package com.eFinanceGroup10.eFinance.dto;

import java.time.LocalDate;

/**
 * Admin transaction monitoring. All filters are optional and combinable.
 * type: ALL, INCOME or EXPENSE. sortBy: DATE (newest first), AMOUNT (largest first) or CATEGORY.
 */
public record MonitorRequest(Long userId, Long categoryId, LocalDate date, String type, String sortBy) {}
