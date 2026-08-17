package com.fooddelivery.controller;

import com.fooddelivery.dto.LoginDto;
import com.fooddelivery.dto.UserRegistrationDto;
import com.fooddelivery.service.UserService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/")
    public String welcome() {
        return "welcome";
    }

    @GetMapping("/register")
    public String showRegisterForm(Model model) {
        model.addAttribute("user", new UserRegistrationDto());
        return "register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("user") UserRegistrationDto dto,
            BindingResult result,
            Model model) {
        if (result.hasErrors()) {
            return "register";
        }

        try {
            userService.registerUser(dto);
            return "redirect:/login";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            return "register";
        }
    }

    @GetMapping("/login")
    public String showLoginForm(Model model) {
        model.addAttribute("loginDto", new LoginDto());
        return "login";
    }

    @GetMapping("/admin/login")
    public String showAdminLoginForm(Model model) {
        model.addAttribute("loginDto", new LoginDto());
        return "admin/login";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/";
    }

    @GetMapping("/forgot-password")
    public String showForgotPasswordForm() {
        return "forgot-password";
    }

    @PostMapping("/forgot-password")
    public String processForgotPassword(@org.springframework.web.bind.annotation.RequestParam String email,
            @org.springframework.web.bind.annotation.RequestParam(required = false) String otp,
            @org.springframework.web.bind.annotation.RequestParam(required = false) String newPassword,
            @org.springframework.web.bind.annotation.RequestParam(required = false) String confirmPassword,
            @org.springframework.web.bind.annotation.RequestParam(defaultValue = "requestOtp") String action,
            Model model) {
        model.addAttribute("emailValue", email);
        try {
            if ("resetPassword".equals(action)) {
                userService.completePasswordReset(email, otp, newPassword, confirmPassword);
                model.addAttribute("successMessage", "Password reset successful. Please log in with your new password.");
            } else {
                userService.initiatePasswordReset(email);
                model.addAttribute("successMessage", "A 6-digit OTP has been sent to your email. Enter it below to set a new password.");
            }
        } catch (IllegalArgumentException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
        }
        return "forgot-password";
    }
}
