package com.fooddelivery.service;

import com.fooddelivery.dto.LoginDto;
import com.fooddelivery.dto.UserRegistrationDto;
import com.fooddelivery.entity.User;
import com.fooddelivery.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import jakarta.persistence.criteria.Predicate;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class UserService {

    private static final Duration OTP_TTL = Duration.ofMinutes(10);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;
    private final Map<String, OtpEntry> passwordResetOtps = new ConcurrentHashMap<>();

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder, EmailService emailService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.emailService = emailService;
    }

    public User registerUser(UserRegistrationDto dto) {
        if (userRepository.existsByEmail(dto.getEmail())) {
            throw new IllegalArgumentException("Email already exists. Please choose another email.");
        }
        if (!dto.getPassword().equals(dto.getConfirmPassword())) {
            throw new IllegalArgumentException("Passwords do not match.");
        }

        User user = new User();
        user.setFullName(dto.getFullName());
        user.setEmail(dto.getEmail());
        user.setPhoneNumber(dto.getPhoneNumber());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));

        User savedUser = userRepository.save(user);

        // Send registration confirmation email
        emailService.sendWelcomeEmail(savedUser);

        return savedUser;
    }

    public User loginUser(LoginDto dto) {
        User user = userRepository.findByEmail(dto.getEmail()).orElse(null);
        if (user != null && passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
            return user;
        }
        return null;
    }

    public User findById(Long id) {
        return userRepository.findById(java.util.Objects.requireNonNull(id)).orElseThrow();
    }

    public User updateProfile(Long id, String fullName, String phone) {
        User user = findById(id);
        user.setFullName(fullName);
        user.setPhoneNumber(phone);
        return userRepository.save(user);
    }

    public void changePassword(Long id, String oldPassword, String newPassword) {
        User user = findById(id);
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new IllegalArgumentException("Incorrect current password.");
        }
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }

    public String initiatePasswordReset(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("No account found with that email."));
        String otp = String.format("%06d", (int) (Math.random() * 900000) + 100000);
        passwordResetOtps.put(normalizeEmail(email), new OtpEntry(otp, Instant.now().plus(OTP_TTL)));
        emailService.sendPasswordResetOtpEmail(user, otp);
        return otp;
    }

    public void completePasswordReset(String email, String otp, String newPassword, String confirmPassword) {
        if (newPassword == null || newPassword.isBlank()) {
            throw new IllegalArgumentException("New password is required.");
        }
        if (!newPassword.equals(confirmPassword)) {
            throw new IllegalArgumentException("Passwords do not match.");
        }

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("No account found with that email."));

        OtpEntry entry = passwordResetOtps.get(normalizeEmail(email));
        if (entry == null || entry.isExpired()) {
            passwordResetOtps.remove(normalizeEmail(email));
            throw new IllegalArgumentException("Your OTP has expired. Please request a new one.");
        }
        if (!entry.getOtp().equals(otp)) {
            throw new IllegalArgumentException("Invalid OTP. Please try again.");
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
        passwordResetOtps.remove(normalizeEmail(email));
    }

    public void resetPassword(String email) {
        initiatePasswordReset(email);
    }

    private String normalizeEmail(String email) {
        return email == null ? "" : email.trim().toLowerCase();
    }

    private static class OtpEntry {
        private final String otp;
        private final Instant expiresAt;

        private OtpEntry(String otp, Instant expiresAt) {
            this.otp = otp;
            this.expiresAt = expiresAt;
        }

        private String getOtp() {
            return otp;
        }

        private boolean isExpired() {
            return Instant.now().isAfter(expiresAt);
        }
    }

    public Page<User> getAllUsers(String search, String role, String status, Pageable pageable) {
        return userRepository.findAll((Specification<User>) (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (search != null && !search.isEmpty()) {
                String searchPattern = "%" + search.toLowerCase() + "%";
                Predicate nameMatch = cb.like(cb.lower(root.get("fullName")), searchPattern);
                Predicate emailMatch = cb.like(cb.lower(root.get("email")), searchPattern);
                Predicate phoneMatch = cb.like(cb.lower(root.get("phoneNumber")), searchPattern);
                predicates.add(cb.or(nameMatch, emailMatch, phoneMatch));
            }

            if (role != null && !role.isEmpty()) {
                predicates.add(cb.equal(root.get("role"), role));
            }

            if (status != null && !status.isEmpty()) {
                predicates.add(cb.equal(root.get("status"), status));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        }, pageable);
    }

    public void toggleUserStatus(Long userId) {
        User user = findById(userId);
        if ("Active".equalsIgnoreCase(user.getStatus())) {
            user.setStatus("Deactivated");
        } else {
            user.setStatus("Active");
        }
        userRepository.save(user);
    }

    public void deleteUser(Long userId) {
        userRepository.deleteById(userId);
    }
}
