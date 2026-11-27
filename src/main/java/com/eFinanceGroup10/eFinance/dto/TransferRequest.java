package com.eFinanceGroup10.eFinance.dto;

import java.math.BigDecimal;

/** Moves money between two of the user's wallets. The amount is in the source wallet's currency. */
public record TransferRequest(Long fromWalletId, Long toWalletId, BigDecimal amount, String categoryName) {}
