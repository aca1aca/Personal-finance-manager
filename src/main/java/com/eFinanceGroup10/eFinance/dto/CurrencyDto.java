package com.eFinanceGroup10.eFinance.dto;

import com.eFinanceGroup10.eFinance.model.Currency;

import java.math.BigDecimal;

public record CurrencyDto(String code, BigDecimal rateToEur) {

    public static CurrencyDto of(Currency c) {
        return new CurrencyDto(c.getCode(), c.getRateToEur());
    }
}
