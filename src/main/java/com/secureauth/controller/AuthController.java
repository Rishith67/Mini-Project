package com.secureauth.controller;

import com.secureauth.dto.AuthDTOs;
import com.secureauth.model.User;
import com.secureauth.service.TotpService;
import com.secureauth.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;

@Controller
public class AuthController {

    private static final Logger log = LoggerFactory.getLogger(AuthController.class);

    private final UserService userService;
    private final TotpService totpService;

    public AuthController(UserService userService, TotpService totpService) {
        this.userService = userService;
        this.totpService = totpService;
    }

    // ── HOME ─────────────────────────────────────────────────────────────────

    @GetMapping("/")
    public String home(Authentication auth, HttpSession session) {
        if (auth != null && auth.isAuthenticated()
                && Boolean.TRUE.equals(session.getAttribute("MFA_AUTHENTICATED"))) {
            return "redirect:/dashboard";
        }
        return "redirect:/login";
    }

    // ── REGISTER ──────────────────────────────────────────────────────────────

    @GetMapping("/register")
    public String showRegister(Model model, Authentication auth, HttpSession session) {
        if (auth != null && auth.isAuthenticated()
                && Boolean.TRUE.equals(session.getAttribute("MFA_AUTHENTICATED"))) {
            return "redirect:/dashboard";
        }
        model.addAttribute("registerRequest", new AuthDTOs.RegisterRequest());
        return "register";
    }

    @PostMapping("/register")
    public String processRegister(
            @Valid @ModelAttribute("registerRequest") AuthDTOs.RegisterRequest request,
            BindingResult result,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            return "register";
        }
        try {
            User newUser = userService.registerUser(request);
            log.info("User registered: {}", newUser.getUsername());
            redirectAttributes.addFlashAttribute("info",
                    "Account created! Please log in, then scan the QR code to set up your authenticator.");
            return "redirect:/login";
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            return "register";
        }
    }

    // ── LOGIN ─────────────────────────────────────────────────────────────────

    @GetMapping("/login")
    public String showLogin(
            @RequestParam(required = false) String error,
            @RequestParam(required = false) String logout,
            @RequestParam(required = false) String expired,
            Model model,
            Authentication auth,
            HttpSession session) {

        if (auth != null && auth.isAuthenticated()
                && Boolean.TRUE.equals(session.getAttribute("MFA_AUTHENTICATED"))) {
            return "redirect:/dashboard";
        }
        if (error != null)   model.addAttribute("error", "Invalid username or password.");
        if (logout != null)  model.addAttribute("success", "You have been logged out securely.");
        if (expired != null) model.addAttribute("error", "Your session has expired. Please login again.");
        return "login";
    }

    // ── MFA VALIDATE (every login after password) ─────────────────────────────

    @GetMapping("/mfa/validate")
    public String showMfaValidate(HttpSession session, Authentication auth, Model model,
                                   RedirectAttributes ra) {
        if (auth == null || !auth.isAuthenticated()) return "redirect:/login";

        if (Boolean.TRUE.equals(session.getAttribute("MFA_AUTHENTICATED"))) {
            return "redirect:/dashboard";
        }

        String username = auth.getName();
        Optional<User> userOpt = userService.findByUsername(username);
        if (userOpt.isEmpty()) return "redirect:/login";

        User user = userOpt.get();
        if (!user.isMfaVerified()) return "redirect:/mfa/setup";

        // Show any flash error from a previous failed attempt
        model.addAttribute("username", username);
        return "mfa-validate";
    }

    @PostMapping("/mfa/validate")
    public String processMfaValidate(
            @RequestParam("otpCode") String otpCode,
            HttpServletRequest request,
            HttpSession session,
            Authentication auth,
            RedirectAttributes ra) {

        if (auth == null || !auth.isAuthenticated()) return "redirect:/login";

        String username = auth.getName();
        Optional<User> userOpt = userService.findByUsername(username);
        if (userOpt.isEmpty()) return "redirect:/login";

        User user = userOpt.get();

        if (userService.isAccountLocked(user)) {
            SecurityContextHolder.clearContext();
            session.invalidate();
            ra.addFlashAttribute("error",
                    "Account locked — too many failed attempts. Try again in 15 minutes.");
            return "redirect:/login";
        }

        boolean valid = totpService.verifyCode(user.getTotpSecret(), otpCode.trim());
        if (valid) {
            session.setAttribute("MFA_AUTHENTICATED", true);
            userService.recordSuccessfulLogin(username, request.getRemoteAddr());
            log.info("MFA validated for: {}", username);
            return "redirect:/dashboard";
        } else {
            userService.increaseFailedAttempts(username);
            ra.addFlashAttribute("error", "Invalid OTP code. Please try again.");
            return "redirect:/mfa/validate";
        }
    }

    // ── MFA SETUP (first login only) ──────────────────────────────────────────

    @GetMapping("/mfa/setup")
    public String showMfaSetup(HttpSession session, Authentication auth, Model model) {
        if (auth == null || !auth.isAuthenticated()) return "redirect:/login";

        if (Boolean.TRUE.equals(session.getAttribute("MFA_AUTHENTICATED"))) {
            return "redirect:/dashboard";
        }

        String username = auth.getName();
        Optional<User> userOpt = userService.findByUsername(username);
        if (userOpt.isEmpty()) return "redirect:/login";

        User user = userOpt.get();
        if (user.isMfaVerified()) return "redirect:/mfa/validate";

        model.addAttribute("qrCode", totpService.generateQrCodeImage(user.getTotpSecret(), username));
        model.addAttribute("secretKey", totpService.formatSecretKey(user.getTotpSecret()));
        model.addAttribute("username", username);
        return "mfa-setup";
    }

    @PostMapping("/mfa/setup/verify")
    public String verifyMfaSetup(
            @RequestParam("otpCode") String otpCode,
            Authentication auth,
            HttpSession session,
            RedirectAttributes ra,
            HttpServletRequest request) {

        if (auth == null || !auth.isAuthenticated()) return "redirect:/login";

        String username = auth.getName();
        Optional<User> userOpt = userService.findByUsername(username);
        if (userOpt.isEmpty()) return "redirect:/login";

        User user = userOpt.get();
        boolean valid = totpService.verifyCode(user.getTotpSecret(), otpCode.trim());

        if (valid) {
            userService.completeMfaSetup(username);
            session.setAttribute("MFA_AUTHENTICATED", true);
            userService.recordSuccessfulLogin(username, request.getRemoteAddr());
            log.info("MFA setup verified for: {}", username);
            ra.addFlashAttribute("success", "Authenticator setup complete! Your account is now MFA-protected.");
            return "redirect:/dashboard";
        } else {
            ra.addFlashAttribute("error", "Invalid OTP. Please try again — make sure you're reading the current code.");
            return "redirect:/mfa/setup";
        }
    }

    // ── DASHBOARD ─────────────────────────────────────────────────────────────

    @GetMapping("/dashboard")
    public String dashboard(Authentication auth, HttpSession session, Model model) {
        if (auth == null || !auth.isAuthenticated()) return "redirect:/login";
        if (!Boolean.TRUE.equals(session.getAttribute("MFA_AUTHENTICATED"))) {
            return "redirect:/mfa/validate";
        }

        String username = auth.getName();
        userService.findByUsername(username).ifPresent(user -> {
            model.addAttribute("user", user);
            model.addAttribute("username", user.getUsername());
            model.addAttribute("fullName", user.getFullName());
            model.addAttribute("email", user.getEmail());
            model.addAttribute("lastLogin", user.getLastLogin());
            model.addAttribute("lastLoginIp", user.getLastLoginIp());
            model.addAttribute("role", user.getRole().name());
            model.addAttribute("createdAt", user.getCreatedAt());
        });
        return "dashboard";
    }
}
