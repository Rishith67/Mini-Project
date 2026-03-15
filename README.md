# SecureAuth — MFA Authentication System

A full-stack Spring Boot application implementing **TOTP-based Multi-Factor Authentication** (RFC 6238).

---

## Tech Stack

| Layer | Technology |
|---|---|
| Backend | Spring Boot 3.2, Spring Security 6 |
| MFA Algorithm | TOTP (RFC 6238 / HMAC-SHA1) |
| Database | H2 (in-memory, swap for PostgreSQL) |
| Templates | Thymeleaf |
| Password Hashing | BCrypt (cost 12) |
| QR Code | ZXing (Google) |
| Build | Maven |

---

## Quick Start

### Prerequisites
- Java 17+
- Maven 3.8+
- Google Authenticator / Authy (mobile app)

### Run
```bash
cd mfa-auth
mvn spring-boot:run
```

Open: **http://localhost:8080**

---

## Authentication Flow

```
1. Register  →  /register
              ↓
2. Login     →  /login         (password check)
              ↓
3. MFA Setup →  /mfa/setup     (FIRST LOGIN ONLY — scan QR code)
              ↓
4. MFA OTP   →  /mfa/validate  (every login — enter 6-digit code)
              ↓
5. Dashboard →  /dashboard     (fully authenticated)
```

---

## Security Features

### TOTP (RFC 6238)
- HMAC-SHA1 algorithm
- 6-digit codes, 30-second window
- QR code generation via ZXing
- Manual key entry supported (formatted in groups of 4)

### Password Security
- BCrypt hashing with cost factor 12
- Validation: min 8 chars, uppercase + lowercase + number + special char
- Password strength meter on registration

### Brute Force Protection
- 5 failed attempts → account locked for 15 minutes
- Auto-unlock after lock duration expires

### Session Security
- HttpOnly cookies (no JS access)
- Session invalidated on logout
- Max 1 concurrent session per user
- 30-minute session timeout
- MFA_AUTHENTICATED flag required for dashboard access

### HTTP Security Headers
- Content Security Policy
- X-Frame-Options: SAMEORIGIN
- Referrer Policy: strict-origin-when-cross-origin

---

## Project Structure

```
src/main/java/com/secureauth/
├── SecureAuthApplication.java        # Entry point
├── config/
│   └── SecurityConfig.java           # Spring Security config
├── controller/
│   └── AuthController.java           # All routes & flow logic
├── dto/
│   └── AuthDTOs.java                 # Request/response objects
├── model/
│   └── User.java                     # JPA entity
├── repository/
│   └── UserRepository.java           # Data access
├── security/
│   └── CustomUserDetailsService.java # Spring Security integration
└── service/
    ├── TotpService.java              # TOTP generation & verification
    └── UserService.java              # User management & security

src/main/resources/
├── application.properties
└── templates/
    ├── login.html                    # Login page
    ├── register.html                 # Registration
    ├── mfa-setup.html                # First-time QR setup
    ├── mfa-validate.html             # OTP entry on login
    ├── dashboard.html                # Protected dashboard
    └── error.html                    # Error page
```

---

## Routes

| Route | Method | Auth | Description |
|---|---|---|---|
| `/` | GET | — | Redirects to login/dashboard |
| `/register` | GET/POST | — | New user registration |
| `/login` | GET/POST | — | Password authentication |
| `/mfa/setup` | GET | Partial | QR code display (first login) |
| `/mfa/setup/verify` | POST | Partial | Confirm QR scan |
| `/mfa/validate` | GET/POST | Partial | OTP entry on every login |
| `/dashboard` | GET | Full | Protected dashboard |
| `/logout` | POST | Full | Sign out |

---

## Switching to PostgreSQL

In `application.properties`, replace:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/secureauth
spring.datasource.username=your_user
spring.datasource.password=your_password
spring.jpa.database-platform=org.hibernate.dialect.PostgreSQLDialect
spring.jpa.hibernate.ddl-auto=update
```

And add to `pom.xml`:
```xml
<dependency>
    <groupId>org.postgresql</groupId>
    <artifactId>postgresql</artifactId>
    <scope>runtime</scope>
</dependency>
```

---

## FIDO2/WebAuthn Extension (Next Steps)

To add hardware key (FIDO2) support alongside TOTP:

1. Add `spring-security-webauthn` dependency (Spring Security 6.3+)
2. Create `WebAuthnController` for registration/authentication ceremonies
3. Store credential IDs and public keys in a new `WebAuthnCredential` entity
4. Offer user a choice: "Use Authenticator App" vs "Use Security Key"

---

## H2 Console (Development)

Access the database at: **http://localhost:8080/h2-console**  
JDBC URL: `jdbc:h2:mem:secureauth` · User: `sa` · Password: *(empty)*
