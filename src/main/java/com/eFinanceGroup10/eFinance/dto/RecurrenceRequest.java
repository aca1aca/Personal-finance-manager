package com.eFinanceGroup10.eFinance.dto;

import java.time.LocalDate;

public record RecurrenceRequest(String frequency, LocalDate endDate) {}
