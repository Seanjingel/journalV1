package com.tradejournal.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Data
@AllArgsConstructor
@Builder
public class AuthResponse<T> {
    private String message;
    private String token;
    private T data;

    public static <T> AuthResponse<T> success(String message, String token) {
        return new AuthResponse<>(message, token, null);
    }

    public static <T> AuthResponse<T> successWithData(String message, String token, T data) {
        return new AuthResponse<>(message, token, data);
    }

    public static <T> AuthResponse<T> error(String message) {
        return new AuthResponse<>(message, null, null);
    }
}
