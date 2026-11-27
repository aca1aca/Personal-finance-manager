package com.eFinanceGroup10.eFinance.dto;

import com.eFinanceGroup10.eFinance.model.Wallet;

import java.math.BigDecimal;
import java.time.LocalDate;

public record WalletResponse(Long id, String name, BigDecimal currentBalance, String currency, String owner,
                             boolean savings, LocalDate createdDate, boolean archived) {

    public static WalletResponse of(Wallet w) {
        return new WalletResponse(w.getId(), w.getName(), w.getCurrentBalance(), w.getCurrencyCode(),
                w.getUser().getEmail(), w.isSavings(), w.getCreatedDate(), w.isArchived());
    }
}
