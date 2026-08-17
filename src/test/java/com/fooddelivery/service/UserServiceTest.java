package com.fooddelivery.service;

import com.fooddelivery.entity.User;
import com.fooddelivery.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class UserServiceTest {

    @Test
    void initiatePasswordResetShouldGenerateOtpAndSendEmail() {
        StubUserRepository repository = new StubUserRepository();
        UserRepository userRepository = repository.create();
        PasswordEncoder passwordEncoder = new StubPasswordEncoder();
        RecordingEmailService emailService = new RecordingEmailService();
        UserService userService = new UserService(userRepository, passwordEncoder, emailService);

        User user = new User();
        user.setEmail("jane@example.com");
        user.setFullName("Jane Doe");
        repository.saveUser(user);

        String otp = userService.initiatePasswordReset("jane@example.com");

        assertThat(otp).hasSize(6);
        assertThat(emailService.sentOtps).containsEntry("jane@example.com", otp);
    }

    @Test
    void completePasswordResetShouldUpdatePasswordWhenOtpMatches() {
        StubUserRepository repository = new StubUserRepository();
        UserRepository userRepository = repository.create();
        PasswordEncoder passwordEncoder = new StubPasswordEncoder();
        RecordingEmailService emailService = new RecordingEmailService();
        UserService userService = new UserService(userRepository, passwordEncoder, emailService);

        User user = new User();
        user.setEmail("jane@example.com");
        user.setFullName("Jane Doe");
        user.setPassword("old-password");
        repository.saveUser(user);

        String otp = userService.initiatePasswordReset("jane@example.com");
        userService.completePasswordReset("jane@example.com", otp, "NewPass123", "NewPass123");

        assertThat(user.getPassword()).isEqualTo("encoded:NewPass123");
    }

    @Test
    void completePasswordResetShouldRejectInvalidOtp() {
        StubUserRepository repository = new StubUserRepository();
        UserRepository userRepository = repository.create();
        PasswordEncoder passwordEncoder = new StubPasswordEncoder();
        RecordingEmailService emailService = new RecordingEmailService();
        UserService userService = new UserService(userRepository, passwordEncoder, emailService);

        User user = new User();
        user.setEmail("jane@example.com");
        user.setFullName("Jane Doe");
        repository.saveUser(user);

        userService.initiatePasswordReset("jane@example.com");

        assertThrows(IllegalArgumentException.class,
                () -> userService.completePasswordReset("jane@example.com", "000000", "NewPass123", "NewPass123"));
    }

    private static class StubUserRepository {
        private final Map<String, User> users = new HashMap<>();

        UserRepository create() {
            InvocationHandler handler = (proxy, method, args) -> {
                String methodName = method.getName();
                if ("findByEmail".equals(methodName)) {
                    String email = (String) args[0];
                    return Optional.ofNullable(users.get(email.toLowerCase()));
                }
                if ("existsByEmail".equals(methodName)) {
                    String email = (String) args[0];
                    return users.containsKey(email.toLowerCase());
                }
                if ("save".equals(methodName)) {
                    User user = (User) args[0];
                    users.put(user.getEmail().toLowerCase(), user);
                    return user;
                }
                if ("findById".equals(methodName)) {
                    return Optional.empty();
                }
                if ("count".equals(methodName)) {
                    return (long) users.size();
                }
                if ("deleteById".equals(methodName) || "delete".equals(methodName) || "deleteAll".equals(methodName)) {
                    return null;
                }
                if ("toString".equals(methodName)) {
                    return "StubUserRepository";
                }
                return defaultValue(method.getReturnType());
            };

            return (UserRepository) Proxy.newProxyInstance(
                    UserRepository.class.getClassLoader(),
                    new Class[]{UserRepository.class},
                    handler);
        }

        void saveUser(User user) {
            users.put(user.getEmail().toLowerCase(), user);
        }

        private Object defaultValue(Class<?> returnType) {
            if (returnType == boolean.class) {
                return false;
            }
            if (returnType == int.class || returnType == long.class || returnType == double.class || returnType == float.class || returnType == short.class || returnType == byte.class) {
                return 0;
            }
            if (returnType == char.class) {
                return '\0';
            }
            return null;
        }
    }

    private static class StubPasswordEncoder implements PasswordEncoder {
        @Override
        public String encode(CharSequence rawPassword) {
            return "encoded:" + rawPassword;
        }

        @Override
        public boolean matches(CharSequence rawPassword, String encodedPassword) {
            return encodedPassword.equals("encoded:" + rawPassword);
        }
    }

    private static class RecordingEmailService extends EmailService {
        private final java.util.Map<String, String> sentOtps = new java.util.HashMap<>();

        RecordingEmailService() {
            super(null, null, false, "");
        }

        @Override
        public EmailResult sendPasswordResetOtpEmail(User user, String otp) {
            sentOtps.put(user.getEmail(), otp);
            return EmailResult.success("sent");
        }
    }
}
