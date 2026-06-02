package com.codepulse.api.dto.auth;

public class AuthResponse {
    private String token;
    private String tokenType = "Bearer";
    private UserProfileDto user;

    public AuthResponse() {}
    public AuthResponse(String token, UserProfileDto user) {
        this.token = token;
        this.user  = user;
    }

    public String getToken()            { return token; }
    public void setToken(String v)      { this.token = v; }
    public String getTokenType()        { return tokenType; }
    public UserProfileDto getUser()     { return user; }
    public void setUser(UserProfileDto v) { this.user = v; }

    public static Builder builder()     { return new Builder(); }

    public static class Builder {
        private final AuthResponse r = new AuthResponse();
        public Builder token(String v)      { r.token = v; return this; }
        public Builder user(UserProfileDto v) { r.user = v; return this; }
        public AuthResponse build()         { return r; }
    }
}
