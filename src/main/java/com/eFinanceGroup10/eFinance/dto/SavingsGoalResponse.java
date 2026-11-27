package com.eFinanceGroup10.eFinance.dto;

import com.eFinanceGroup10.eFinance.model.SavingsGoal;
import com.eFinanceGroup10.eFinance.model.Wallet;

import java.math.BigDecimal;
import java.time.LocalDate;

/** A savings goal together with the wallet's current balance, for showing progress. */
public record SavingsGoalResponse(Long id, BigDecimal targetAmount, LocalDate deadline, Long walletId,
                                  String walletName, String currency, BigDecimal currentBalance, boolean archived) {

    public static SavingsGoalResponse of(SavingsGoal g, Wallet w) {
        return new SavingsGoalResponse(g.getId(), g.getTargetAmount(), g.getDeadline(), w.getId(), w.getName(),
                w.getCurrencyCode(), w.getCurrentBalance(), w.isArchived());
    }
}
