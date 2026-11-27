package com.eFinanceGroup10.eFinance.dto;

import com.eFinanceGroup10.eFinance.model.User;

public record LoginResponse(Long id, String email, String firstName, String role, String token) {

    public static LoginResponse of(User user, String token) {
        return new LoginResponse(user.getId(), user.getEmail(), user.getFirstName(), user.getRole().name(), token);
    }
}
