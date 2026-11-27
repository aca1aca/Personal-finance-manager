package com.eFinanceGroup10.eFinance.controller;

import com.eFinanceGroup10.eFinance.dto.ApiResponse;
import com.eFinanceGroup10.eFinance.dto.CategoryRequest;
import com.eFinanceGroup10.eFinance.dto.CategoryResponse;
import com.eFinanceGroup10.eFinance.dto.UserPrincipal;
import com.eFinanceGroup10.eFinance.model.Category;
import com.eFinanceGroup10.eFinance.model.TransactionType;
import com.eFinanceGroup10.eFinance.repository.CategoryRepository;
import com.eFinanceGroup10.eFinance.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Categories available to the logged-in user: active predefined ones plus the user's own. */
@RestController
@PreAuthorize("hasAuthority('USER')")
@RequestMapping("/api/user/categories")
public class CategoryController {

    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;

    public CategoryController(CategoryRepository categoryRepository, UserRepository userRepository) {
        this.categoryRepository = categoryRepository;
        this.userRepository = userRepository;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<CategoryResponse>>> getCategories(@AuthenticationPrincipal UserPrincipal user) {
        List<CategoryResponse> categories = categoryRepository.findAvailableToUser(user.getId()).stream()
                .map(CategoryResponse::of).toList();
        return ResponseEntity.ok(ApiResponse.ok("OK", categories));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<CategoryResponse>> addCategory(@RequestBody CategoryRequest request,
                                                                     @AuthenticationPrincipal UserPrincipal user) {
        TransactionType type = parseType(request.type());
        if (request.name() == null || request.name().isBlank() || type == null) {
            return new ResponseEntity<>(ApiResponse.error("Name and type (INCOME / EXPENSE) are required"), HttpStatus.BAD_REQUEST);
        }
        String name = request.name().trim();
        boolean exists = categoryRepository.findAvailableToUser(user.getId()).stream()
                .anyMatch(c -> c.getName().equalsIgnoreCase(name));
        if (exists) {
            return new ResponseEntity<>(ApiResponse.error("This category already exists"), HttpStatus.BAD_REQUEST);
        }

        Category category = new Category();
        category.setName(name);
        category.setType(type);
        category.setPredefined(false);
        category.setOwner(userRepository.getReferenceById(user.getId()));
        Category saved = categoryRepository.save(category);
        return new ResponseEntity<>(ApiResponse.ok("Category added", CategoryResponse.of(saved)), HttpStatus.CREATED);
    }

    static TransactionType parseType(String value) {
        if (value == null) return null;
        try {
            return TransactionType.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
