package com.aub.smd.auth.controller;

import java.security.Principal;
import java.time.Duration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Sign-in page ({@code GET /login}, with {@code ?error}, {@code ?expired}, {@code ?logout} messages).
 * <p>
 * POST /login and POST /logout are handled by Spring Security ({@code SecurityConfig}).
 */
@Controller
class LoginController {

    private final Duration idleTimeout;

    LoginController(@Value("${spring.session.timeout}") Duration idleTimeout) {
        this.idleTimeout = idleTimeout;
    }

    @GetMapping("/login")
    String login(Principal principal, Model model) {
        if (principal != null) {
            return "redirect:/dashboard";
        }
        model.addAttribute("timeoutMinutes", idleTimeout.toMinutes());
        return "auth/login";
    }
}
