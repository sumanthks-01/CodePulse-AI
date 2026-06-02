package com.codepulse.api.dto.auth;

import com.codepulse.api.entity.User;
import java.time.LocalDateTime;

public class UserProfileDto {
    private Long id;
    private String username;
    private String email;
    private String fullName;
    private String avatarUrl;
    private String role;
    private LocalDateTime createdAt;

    public UserProfileDto() {}

    public static UserProfileDto from(User user) {
        UserProfileDto dto = new UserProfileDto();
        dto.id        = user.getId();
        dto.username  = user.getUsername();
        dto.email     = user.getEmail();
        dto.fullName  = user.getFullName();
        dto.avatarUrl = user.getAvatarUrl();
        dto.role      = user.getRole().name();
        dto.createdAt = user.getCreatedAt();
        return dto;
    }

    public Long getId()                   { return id; }
    public String getUsername()           { return username; }
    public String getEmail()              { return email; }
    public String getFullName()           { return fullName; }
    public String getAvatarUrl()          { return avatarUrl; }
    public String getRole()               { return role; }
    public LocalDateTime getCreatedAt()   { return createdAt; }

    public static Builder builder() { return new Builder(); }
    public static class Builder {
        private final UserProfileDto dto = new UserProfileDto();
        public Builder id(Long v)             { dto.id = v; return this; }
        public Builder username(String v)     { dto.username = v; return this; }
        public Builder email(String v)        { dto.email = v; return this; }
        public Builder fullName(String v)     { dto.fullName = v; return this; }
        public Builder avatarUrl(String v)    { dto.avatarUrl = v; return this; }
        public Builder role(String v)         { dto.role = v; return this; }
        public Builder createdAt(LocalDateTime v) { dto.createdAt = v; return this; }
        public UserProfileDto build()         { return dto; }
    }
}
