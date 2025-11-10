
package com.example.backend.controller;

import com.example.backend.model.User;
import com.example.backend.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@RestController
@RequestMapping("/api/password")
@CrossOrigin(origins = "http://localhost:3000")
public class PasswordResetController {

    private static final Logger logger = LoggerFactory.getLogger(PasswordResetController.class);

    @Autowired
    private UserRepository userRepository;

    private final Map<String, String> resetTokens = new ConcurrentHashMap<>();
    private final Map<String, Long> tokenExpiry = new ConcurrentHashMap<>();

    @PostMapping("/reset-request")
    public ResponseEntity<?> requestPasswordReset(@RequestBody Map<String, String> request) {
        String email = request.get("email");

        logger.info("Password reset requested for email: {}", email);

        Optional<User> userOpt = userRepository.findByEmail(email);

        if (userOpt.isEmpty()) {
            return ResponseEntity.ok(Map.of(
                    "message", "Если email существует, на него будет отправлена ссылка для восстановления"
            ));
        }

        User user = userOpt.get();

        String resetToken = UUID.randomUUID().toString();
        resetTokens.put(resetToken, user.getUsername());
        tokenExpiry.put(resetToken, System.currentTimeMillis() + 3600000);

        logger.info("Reset token generated for user: {} (token: {})", user.getUsername(), resetToken);
        logger.info("DEMO: Reset link: http://localhost:3000/reset-password?token={}", resetToken);

        return ResponseEntity.ok(Map.of(
                "message", "Ссылка для восстановления отправлена на email",
                "demoToken", resetToken
        ));
    }

    @GetMapping("/validate-token")
    public ResponseEntity<?> validateToken(@RequestParam String token) {
        logger.info("Validating reset token: {}", token);

        if (!resetTokens.containsKey(token)) {
            logger.warn("Invalid reset token: {}", token);
            return ResponseEntity.badRequest().body(Map.of(
                    "valid", false,
                    "message", "Недействительный токен"
            ));
        }

        Long expiryTime = tokenExpiry.get(token);
        if (expiryTime == null || System.currentTimeMillis() > expiryTime) {
            logger.warn("Expired reset token: {}", token);
            resetTokens.remove(token);
            tokenExpiry.remove(token);
            return ResponseEntity.badRequest().body(Map.of(
                    "valid", false,
                    "message", "Срок действия токена истёк"
            ));
        }

        return ResponseEntity.ok(Map.of(
                "valid", true,
                "username", resetTokens.get(token)
        ));
    }

    @PostMapping("/reset")
    public ResponseEntity<?> resetPassword(@RequestBody Map<String, String> request) {
        String token = request.get("token");
        String newPassword = request.get("newPassword");

        logger.info("Attempting password reset with token: {}", token);

        if (!resetTokens.containsKey(token)) {
            logger.warn("Reset attempt with invalid token: {}", token);
            return ResponseEntity.badRequest().body("Недействительный токен");
        }

        Long expiryTime = tokenExpiry.get(token);
        if (expiryTime == null || System.currentTimeMillis() > expiryTime) {
            logger.warn("Reset attempt with expired token: {}", token);
            resetTokens.remove(token);
            tokenExpiry.remove(token);
            return ResponseEntity.badRequest().body("Срок действия токена истёк");
        }

        if (newPassword == null || newPassword.length() < 6) {
            return ResponseEntity.badRequest().body("Пароль должен содержать минимум 6 символов");
        }

        String username = resetTokens.get(token);
        Optional<User> userOpt = userRepository.findByUsername(username);

        if (userOpt.isEmpty()) {
            logger.error("User not found for reset token: {}", token);
            return ResponseEntity.badRequest().body("Пользователь не найден");
        }

        User user = userOpt.get();
        user.setPassword(newPassword);
        userRepository.save(user);

        resetTokens.remove(token);
        tokenExpiry.remove(token);

        logger.info("Password successfully reset for user: {}", username);

        return ResponseEntity.ok(Map.of(
                "message", "Пароль успешно изменён",
                "username", username
        ));
    }

    @PostMapping("/change")
    public ResponseEntity<?> changePassword(@RequestBody Map<String, String> request) {
        String username = request.get("username");
        String oldPassword = request.get("oldPassword");
        String newPassword = request.get("newPassword");

        logger.info("Password change requested for user: {}", username);

        Optional<User> userOpt = userRepository.findByUsername(username);

        if (userOpt.isEmpty()) {
            return ResponseEntity.badRequest().body("Пользователь не найден");
        }

        User user = userOpt.get();

        if (!user.getPassword().equals(oldPassword)) {
            logger.warn("Incorrect old password for user: {}", username);
            return ResponseEntity.badRequest().body("Неверный текущий пароль");
        }

        if (newPassword == null || newPassword.length() < 6) {
            return ResponseEntity.badRequest().body("Новый пароль должен содержать минимум 6 символов");
        }

        user.setPassword(newPassword);
        userRepository.save(user);

        logger.info("Password changed successfully for user: {}", username);

        return ResponseEntity.ok(Map.of(
                "message", "Пароль успешно изменён"
        ));
    }
}