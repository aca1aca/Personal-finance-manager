package com.eFinanceGroup10.eFinance.dto;

import java.math.BigDecimal;

/** Create: name, initialBalance, currency, savings. Update: name and/or savings. */
public record WalletRequest(String name, BigDecimal initialBalance, String currency, Boolean savings) {}
