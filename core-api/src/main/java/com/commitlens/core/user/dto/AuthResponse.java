package com.commitlens.core.user.dto;

public record AuthResponse(String accessToken, String tokenType, UserSummaryDto user) {
    public static AuthResponse bearer(String token, UserSummaryDto user) {
        return new AuthResponse(token, "Bearer", user);
    }
}
