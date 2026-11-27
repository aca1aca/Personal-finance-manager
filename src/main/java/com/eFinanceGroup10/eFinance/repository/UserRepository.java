package com.eFinanceGroup10.eFinance.repository;

import com.eFinanceGroup10.eFinance.model.Role;
import com.eFinanceGroup10.eFinance.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    List<User> findAllByRole(Role role);

    long countByRole(Role role);

    List<User> findAllByRoleAndLastActiveAfter(Role role, LocalDateTime since);
}
