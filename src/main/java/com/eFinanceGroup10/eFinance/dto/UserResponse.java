package com.eFinanceGroup10.eFinance.dto;

import com.eFinanceGroup10.eFinance.model.User;

import java.time.LocalDate;
import java.time.LocalDateTime;

/** User data shown to administrators. */
public record UserResponse(Long id, String email, String firstName, String lastName, LocalDate dateOfBirth,
                           boolean blocked, String adminNote, LocalDateTime lastActive) {

    public static UserResponse of(User u) {
        return new UserResponse(u.getId(), u.getEmail(), u.getFirstName(), u.getLastName(), u.getDateOfBirth(),
                u.isBlocked(), u.getAdminNote(), u.getLastActive());
    }
}
