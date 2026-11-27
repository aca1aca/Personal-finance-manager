package com.eFinanceGroup10.eFinance.dto;

/** Common envelope for every API response. */
public record ApiResponse<T>(boolean success, String message, T data, Object errors) {

    public static <T> ApiResponse<T> ok(String message, T data) {
        return new ApiResponse<>(true, message, data, null);
    }

    public static <T> ApiResponse<T> error(String message) {
        return new ApiResponse<>(false, message, null, null);
    }
}
