package com.secureauth.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String username;

    @Column(unique = true, nullable = false)
    private String email;

    @Column(nullable = false)
    private String password;

    @Column(name = "full_name")
    private String fullName;

    @Column(name = "totp_secret")
    private String totpSecret;

    @Column(name = "mfa_enabled")
    private boolean mfaEnabled = false;

    @Column(name = "mfa_verified")
    private boolean mfaVerified = false;

    @Column(name = "account_enabled")
    private boolean accountEnabled = true;

    @Column(name = "account_locked")
    private boolean accountLocked = false;

    @Column(name = "failed_attempts")
    private int failedAttempts = 0;

    @Column(name = "lock_time")
    private LocalDateTime lockTime;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "last_login")
    private LocalDateTime lastLogin;

    @Column(name = "last_login_ip")
    private String lastLoginIp;

    @Enumerated(EnumType.STRING)
    @Column(name = "role")
    private Role role = Role.USER;

    public enum Role { USER, ADMIN }

    public User() {}

    // ── Getters ──────────────────────────────────────────────────────────────
    public Long getId()                  { return id; }
    public String getUsername()          { return username; }
    public String getEmail()             { return email; }
    public String getPassword()          { return password; }
    public String getFullName()          { return fullName; }
    public String getTotpSecret()        { return totpSecret; }
    public boolean isMfaEnabled()        { return mfaEnabled; }
    public boolean isMfaVerified()       { return mfaVerified; }
    public boolean isAccountEnabled()    { return accountEnabled; }
    public boolean isAccountLocked()     { return accountLocked; }
    public int getFailedAttempts()       { return failedAttempts; }
    public LocalDateTime getLockTime()   { return lockTime; }
    public LocalDateTime getCreatedAt()  { return createdAt; }
    public LocalDateTime getLastLogin()  { return lastLogin; }
    public String getLastLoginIp()       { return lastLoginIp; }
    public Role getRole()                { return role; }

    // ── Setters ──────────────────────────────────────────────────────────────
    public void setId(Long id)                          { this.id = id; }
    public void setUsername(String username)            { this.username = username; }
    public void setEmail(String email)                  { this.email = email; }
    public void setPassword(String password)            { this.password = password; }
    public void setFullName(String fullName)            { this.fullName = fullName; }
    public void setTotpSecret(String totpSecret)        { this.totpSecret = totpSecret; }
    public void setMfaEnabled(boolean mfaEnabled)       { this.mfaEnabled = mfaEnabled; }
    public void setMfaVerified(boolean mfaVerified)     { this.mfaVerified = mfaVerified; }
    public void setAccountEnabled(boolean enabled)      { this.accountEnabled = enabled; }
    public void setAccountLocked(boolean locked)        { this.accountLocked = locked; }
    public void setFailedAttempts(int failedAttempts)   { this.failedAttempts = failedAttempts; }
    public void setLockTime(LocalDateTime lockTime)     { this.lockTime = lockTime; }
    public void setCreatedAt(LocalDateTime createdAt)   { this.createdAt = createdAt; }
    public void setLastLogin(LocalDateTime lastLogin)   { this.lastLogin = lastLogin; }
    public void setLastLoginIp(String lastLoginIp)      { this.lastLoginIp = lastLoginIp; }
    public void setRole(Role role)                      { this.role = role; }

    @PrePersist
    protected void onCreate() { this.createdAt = LocalDateTime.now(); }

    // ── Builder ───────────────────────────────────────────────────────────────
    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private final User user = new User();

        public Builder fullName(String v)           { user.fullName = v; return this; }
        public Builder username(String v)           { user.username = v; return this; }
        public Builder email(String v)              { user.email = v; return this; }
        public Builder password(String v)           { user.password = v; return this; }
        public Builder totpSecret(String v)         { user.totpSecret = v; return this; }
        public Builder mfaEnabled(boolean v)        { user.mfaEnabled = v; return this; }
        public Builder mfaVerified(boolean v)       { user.mfaVerified = v; return this; }
        public Builder accountEnabled(boolean v)    { user.accountEnabled = v; return this; }
        public Builder accountLocked(boolean v)     { user.accountLocked = v; return this; }
        public Builder role(User.Role v)            { user.role = v; return this; }
        public User build()                         { return user; }
    }
}

