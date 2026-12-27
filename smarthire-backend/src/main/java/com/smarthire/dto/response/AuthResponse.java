package com.smarthire.dto.response;

/**
 * Response DTO returned upon successful registration or login.
 */
public class AuthResponse {

    private String accessToken;
    private String tokenType = "Bearer";
    private UserSummaryResponse user;

    public AuthResponse() {
    }

    public AuthResponse(String accessToken, UserSummaryResponse user) {
        this.accessToken = accessToken;
        this.tokenType = "Bearer";
        this.user = user;
    }

    public String getAccessToken() {
        return accessToken;
    }

    public void setAccessToken(String accessToken) {
        this.accessToken = accessToken;
    }

    public String getTokenType() {
        return tokenType;
    }

    public void setTokenType(String tokenType) {
        this.tokenType = tokenType;
    }

    public UserSummaryResponse getUser() {
        return user;
    }

    public void setUser(UserSummaryResponse user) {
        this.user = user;
    }
}
