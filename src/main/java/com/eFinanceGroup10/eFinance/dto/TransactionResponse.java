package com.eFinanceGroup10.eFinance.dto;

import com.eFinanceGroup10.eFinance.model.Transaction;

import java.math.BigDecimal;
import java.time.LocalDate;

public record TransactionResponse(Long id, String name, LocalDate date, boolean transfer, String walletName,
                                  String targetWalletName, String currency, String category, BigDecimal amount,
                                  String type, boolean recurring, String frequency) {

    public static TransactionResponse of(Transaction t) {
        Transaction linked = t.getLinkedTransaction();
        return new TransactionResponse(
                t.getId(), t.getName(), t.getTransactionDate(), linked != null,
                t.getWallet().getName(), linked != null ? linked.getWallet().getName() : null,
                t.getWallet().getCurrencyCode(),
                t.getCategory() != null ? t.getCategory().getName() : null,
                t.getAmount(), t.getType() != null ? t.getType().name() : null,
                t.isRecurring(), t.getFrequency() != null ? t.getFrequency().name() : null);
    }
}
