package com.secureauth.service;

import com.secureauth.dto.AuthDTOs;
import com.secureauth.model.User;
import com.secureauth.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class UserService {

    private static final Logger log = LoggerFactory.getLogger(UserService.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final TotpService totpService;

    public static final int MAX_FAILED_ATTEMPTS = 5;
    public static final long LOCK_TIME_DURATION = 15;

    public UserService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       TotpService totpService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.totpService = totpService;
    }

    @Transactional
    public User registerUser(AuthDTOs.RegisterRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new IllegalArgumentException("Username already exists");
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Email already registered");
        }
        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new IllegalArgumentException("Passwords do not match");
        }

        String totpSecret = totpService.generateSecret();

        User user = User.builder()
                .fullName(request.getFullName())
                .username(request.getUsername())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .totpSecret(totpSecret)
                .mfaEnabled(true)
                .mfaVerified(false)
                .accountEnabled(true)
                .accountLocked(false)
                .role(User.Role.USER)
                .build();

        User saved = userRepository.save(user);
        log.info("New user registered: {}", saved.getUsername());
        return saved;
    }

    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    @Transactional
    public void completeMfaSetup(String username) {
        userRepository.findByUsername(username).ifPresent(user -> {
            user.setMfaVerified(true);
            userRepository.save(user);
            log.info("MFA setup completed for user: {}", username);
        });
    }

    @Transactional
    public void recordSuccessfulLogin(String username, String ipAddress) {
        userRepository.findByUsername(username).ifPresent(user -> {
            user.setLastLogin(LocalDateTime.now());
            user.setLastLoginIp(ipAddress);
            user.setFailedAttempts(0);
            user.setAccountLocked(false);
            userRepository.save(user);
        });
    }

    @Transactional
    public void increaseFailedAttempts(String username) {
        userRepository.findByUsername(username).ifPresent(user -> {
            int attempts = user.getFailedAttempts() + 1;
            user.setFailedAttempts(attempts);
            if (attempts >= MAX_FAILED_ATTEMPTS) {
                user.setAccountLocked(true);
                user.setLockTime(LocalDateTime.now());
                log.warn("Account locked: {}", username);
            }
            userRepository.save(user);
        });
    }

    @Transactional
    public boolean unlockIfExpired(User user) {
        if (user.getLockTime() != null) {
            LocalDateTime unlockTime = user.getLockTime().plusMinutes(LOCK_TIME_DURATION);
            if (LocalDateTime.now().isAfter(unlockTime)) {
                user.setAccountLocked(false);
                user.setFailedAttempts(0);
                user.setLockTime(null);
                userRepository.save(user);
                return true;
            }
        }
        return false;
    }

    public boolean isAccountLocked(User user) {
        if (!user.isAccountLocked()) return false;
        if (unlockIfExpired(user)) return false;
        return true;
    }
}
