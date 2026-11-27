package com.eFinanceGroup10.eFinance.controller;

import com.eFinanceGroup10.eFinance.dto.ApiResponse;
import com.eFinanceGroup10.eFinance.dto.CategoryRequest;
import com.eFinanceGroup10.eFinance.dto.CategoryResponse;
import com.eFinanceGroup10.eFinance.dto.CategoryUsage;
import com.eFinanceGroup10.eFinance.model.Category;
import com.eFinanceGroup10.eFinance.model.TransactionType;
import com.eFinanceGroup10.eFinance.repository.CategoryRepository;
import com.eFinanceGroup10.eFinance.repository.TransactionRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

/** Predefined (global) categories, available to every user. */
@RestController
@PreAuthorize("hasAuthority('ADMIN')")
@RequestMapping("/api/admin/categories")
public class AdminCategoryController {

    private final CategoryRepository categoryRepository;
    private final TransactionRepository transactionRepository;

    public AdminCategoryController(CategoryRepository categoryRepository, TransactionRepository transactionRepository) {
        this.categoryRepository = categoryRepository;
        this.transactionRepository = transactionRepository;
    }

    /** All categories (global and users' own); also used by the dashboard filter. */
    @GetMapping
    public ResponseEntity<ApiResponse<List<CategoryResponse>>> getCategories() {
        return ResponseEntity.ok(ApiResponse.ok("OK", categoryRepository.findAll().stream().map(CategoryResponse::of).toList()));
    }

    /** Adds a predefined category, or restores a removed one with the same name. */
    @PostMapping
    public ResponseEntity<ApiResponse<Void>> addCategory(@RequestBody CategoryRequest request) {
        TransactionType type = CategoryController.parseType(request.type());
        if (request.name() == null || request.name().isBlank() || type == null) {
            return new ResponseEntity<>(ApiResponse.error("Name and type (INCOME / EXPENSE) are required"), HttpStatus.BAD_REQUEST);
        }
        String name = request.name().trim();
        List<Category> existing = categoryRepository.findGlobalByName(name);
        if (!existing.isEmpty()) {
            Category category = existing.get(0);
            if (category.isPredefined()) {
                return new ResponseEntity<>(ApiResponse.error("This predefined category already exists"), HttpStatus.BAD_REQUEST);
            }
            category.setPredefined(true);
            category.setType(type);
            categoryRepository.save(category);
            return ResponseEntity.ok(ApiResponse.ok("Category restored", null));
        }

        Category category = new Category();
        category.setName(name);
        category.setType(type);
        category.setPredefined(true);
        category.setOwner(null);
        categoryRepository.save(category);
        return new ResponseEntity<>(ApiResponse.ok("Category added", null), HttpStatus.CREATED);
    }

    /**
     * Removes a predefined category from what users are offered. The row is kept,
     * so existing transactions keep their category.
     */
    @PutMapping("/{id}/remove")
    public ResponseEntity<ApiResponse<Void>> removeCategory(@PathVariable Long id) {
        Optional<Category> found = categoryRepository.findById(id);
        if (found.isEmpty()) {
            return new ResponseEntity<>(ApiResponse.error("Category not found"), HttpStatus.NOT_FOUND);
        }
        Category category = found.get();
        if (!category.isGlobal()) {
            return new ResponseEntity<>(ApiResponse.error("Only predefined categories can be removed"), HttpStatus.BAD_REQUEST);
        }
        category.setPredefined(false);
        categoryRepository.save(category);
        return ResponseEntity.ok(ApiResponse.ok("Category removed", null));
    }

    /** Number of transactions per active predefined category. */
    @GetMapping("/usage")
    public ResponseEntity<ApiResponse<List<CategoryUsage>>> getUsage() {
        List<CategoryUsage> usage = transactionRepository.countByPredefinedCategory().stream()
                .map(row -> new CategoryUsage(row[0].toString(), ((Number) row[1]).longValue()))
                .toList();
        return ResponseEntity.ok(ApiResponse.ok("OK", usage));
    }
}
