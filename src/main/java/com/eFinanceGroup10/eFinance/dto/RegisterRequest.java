package com.eFinanceGroup10.eFinance.dto;

import java.time.LocalDate;

public record RegisterRequest(String firstName, String lastName, String email, String password, LocalDate dateOfBirth) {}
