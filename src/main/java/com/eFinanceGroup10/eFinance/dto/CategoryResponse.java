package com.eFinanceGroup10.eFinance.dto;

import com.eFinanceGroup10.eFinance.model.Category;

public record CategoryResponse(Long id, String name, String type, boolean predefined, boolean global) {

    public static CategoryResponse of(Category c) {
        return new CategoryResponse(c.getId(), c.getName(), c.getType().name(), c.isPredefined(), c.isGlobal());
    }
}
