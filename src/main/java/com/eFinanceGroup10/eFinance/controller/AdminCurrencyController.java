package com.eFinanceGroup10.eFinance.controller;

import com.eFinanceGroup10.eFinance.dto.ApiResponse;
import com.eFinanceGroup10.eFinance.dto.CurrencyDto;
import com.eFinanceGroup10.eFinance.model.Currency;
import com.eFinanceGroup10.eFinance.repository.CurrencyRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

/** Currencies and their exchange rates (value of one unit in EUR). */
@RestController
@PreAuthorize("hasAuthority('ADMIN')")
@RequestMapping("/api/admin/currencies")
public class AdminCurrencyController {

    private final CurrencyRepository currencyRepository;

    public AdminCurrencyController(CurrencyRepository currencyRepository) {
        this.currencyRepository = currencyRepository;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<CurrencyDto>>> getCurrencies() {
        return ResponseEntity.ok(ApiResponse.ok("OK", currencyRepository.findAll().stream().map(CurrencyDto::of).toList()));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<CurrencyDto>> addCurrency(@RequestBody CurrencyDto request) {
        if (request.code() == null || request.code().isBlank() || request.rateToEur() == null || request.rateToEur().signum() <= 0) {
            return new ResponseEntity<>(ApiResponse.error("Code and a positive rate are required"), HttpStatus.BAD_REQUEST);
        }
        String code = request.code().trim().toUpperCase();
        if (currencyRepository.findByCode(code).isPresent()) {
            return new ResponseEntity<>(ApiResponse.error("This currency already exists"), HttpStatus.BAD_REQUEST);
        }
        Currency currency = new Currency();
        currency.setCode(code);
        currency.setRateToEur(request.rateToEur());
        return new ResponseEntity<>(ApiResponse.ok("Currency added", CurrencyDto.of(currencyRepository.save(currency))), HttpStatus.CREATED);
    }

    @PutMapping
    public ResponseEntity<ApiResponse<CurrencyDto>> updateRate(@RequestBody CurrencyDto request) {
        Optional<Currency> found = request.code() == null ? Optional.empty() : currencyRepository.findByCode(request.code());
        if (found.isEmpty()) {
            return new ResponseEntity<>(ApiResponse.error("Currency not found"), HttpStatus.NOT_FOUND);
        }
        if (request.rateToEur() == null || request.rateToEur().signum() <= 0) {
            return new ResponseEntity<>(ApiResponse.error("The rate must be greater than zero"), HttpStatus.BAD_REQUEST);
        }
        Currency currency = found.get();
        currency.setRateToEur(request.rateToEur());
        return ResponseEntity.ok(ApiResponse.ok("Exchange rate updated", CurrencyDto.of(currencyRepository.save(currency))));
    }
}
