package com.codepulse.api.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

/**
 * User entity — maps to the `users` table.
 */
@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String username;

    @Column(nullable = false, unique = true, length = 255)
    private String email;

    @Column(nullable = false, length = 255)
    private String password;

    @Column(name = "full_name", length = 100)
    private String fullName;

    @Column(name = "avatar_url", length = 500)
    private String avatarUrl;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Role role = Role.USER;

    @Column(nullable = false)
    private boolean enabled = true;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.LAZY, optional = true)
    private UserSettings settings;

    public enum Role { USER, ADMIN }

    // ---- Constructors ----
    public User() {}

    // ---- Getters ----
    public Long getId()                   { return id; }
    public String getUsername()           { return username; }
    public String getEmail()              { return email; }
    public String getPassword()           { return password; }
    public String getFullName()           { return fullName; }
    public String getAvatarUrl()          { return avatarUrl; }
    public Role getRole()                 { return role; }
    public boolean isEnabled()            { return enabled; }
    public LocalDateTime getCreatedAt()   { return createdAt; }
    public LocalDateTime getUpdatedAt()   { return updatedAt; }
    public UserSettings getSettings()     { return settings; }

    // ---- Setters ----
    public void setId(Long id)                          { this.id = id; }
    public void setUsername(String username)            { this.username = username; }
    public void setEmail(String email)                  { this.email = email; }
    public void setPassword(String password)            { this.password = password; }
    public void setFullName(String fullName)            { this.fullName = fullName; }
    public void setAvatarUrl(String avatarUrl)          { this.avatarUrl = avatarUrl; }
    public void setRole(Role role)                      { this.role = role; }
    public void setEnabled(boolean enabled)             { this.enabled = enabled; }
    public void setSettings(UserSettings settings)      { this.settings = settings; }

    // ---- Builder ----
    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private final User user = new User();
        public Builder username(String v)   { user.username = v; return this; }
        public Builder email(String v)      { user.email = v; return this; }
        public Builder password(String v)   { user.password = v; return this; }
        public Builder fullName(String v)   { user.fullName = v; return this; }
        public Builder avatarUrl(String v)  { user.avatarUrl = v; return this; }
        public Builder role(Role v)         { user.role = v; return this; }
        public Builder enabled(boolean v)   { user.enabled = v; return this; }
        public User build()                 { return user; }
    }
}
