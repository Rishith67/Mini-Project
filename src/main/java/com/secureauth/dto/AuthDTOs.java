package com.secureauth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class AuthDTOs {

    public static class RegisterRequest {
        @NotBlank(message = "Full name is required")
        @Size(min = 2, max = 50, message = "Name must be 2-50 characters")
        private String fullName;

        @NotBlank(message = "Username is required")
        @Size(min = 3, max = 20, message = "Username must be 3-20 characters")
        @Pattern(regexp = "^[a-zA-Z0-9_]+$", message = "Username can only contain letters, numbers, and underscores")
        private String username;

        @NotBlank(message = "Email is required")
        @Email(message = "Invalid email format")
        private String email;

        @NotBlank(message = "Password is required")
        @Size(min = 8, message = "Password must be at least 8 characters")
        @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$",
                message = "Password must contain uppercase, lowercase, number, and special character")
        private String password;

        @NotBlank(message = "Password confirmation is required")
        private String confirmPassword;

        public String getFullName()          { return fullName; }
        public void setFullName(String v)    { this.fullName = v; }
        public String getUsername()          { return username; }
        public void setUsername(String v)    { this.username = v; }
        public String getEmail()             { return email; }
        public void setEmail(String v)       { this.email = v; }
        public String getPassword()          { return password; }
        public void setPassword(String v)    { this.password = v; }
        public String getConfirmPassword()   { return confirmPassword; }
        public void setConfirmPassword(String v) { this.confirmPassword = v; }
    }

    public static class LoginRequest {
        @NotBlank(message = "Username is required")
        private String username;

        @NotBlank(message = "Password is required")
        private String password;

        public String getUsername()        { return username; }
        public void setUsername(String v)  { this.username = v; }
        public String getPassword()        { return password; }
        public void setPassword(String v)  { this.password = v; }
    }

    public static class MfaVerifyRequest {
        @NotBlank(message = "OTP code is required")
        @Size(min = 6, max = 6, message = "OTP must be exactly 6 digits")
        @Pattern(regexp = "^[0-9]+$", message = "OTP must contain only digits")
        private String otpCode;

        public String getOtpCode()        { return otpCode; }
        public void setOtpCode(String v)  { this.otpCode = v; }
    }

    public static class MfaSetupResponse {
        private String secret;
        private String qrCodeUrl;
        private String qrCodeImage;
        private String manualEntryKey;
        private String username;

        public String getSecret()              { return secret; }
        public void setSecret(String v)        { this.secret = v; }
        public String getQrCodeUrl()           { return qrCodeUrl; }
        public void setQrCodeUrl(String v)     { this.qrCodeUrl = v; }
        public String getQrCodeImage()         { return qrCodeImage; }
        public void setQrCodeImage(String v)   { this.qrCodeImage = v; }
        public String getManualEntryKey()      { return manualEntryKey; }
        public void setManualEntryKey(String v){ this.manualEntryKey = v; }
        public String getUsername()            { return username; }
        public void setUsername(String v)      { this.username = v; }
    }
}

