package com.example.backend.controller;

import com.example.backend.model.User;
import com.example.backend.model.Property;
import com.example.backend.model.Review;
import com.example.backend.repository.UserRepository;
import com.example.backend.repository.PropertyRepository;
import com.example.backend.repository.ReviewRepository;
import com.example.backend.config.JwtUtil;
import com.example.backend.dto.AuthResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "http://localhost:3000")
public class UserController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PropertyRepository propertyRepository;

    @Autowired
    private ReviewRepository reviewRepository;

    @Autowired
    private JwtUtil jwtUtil;

    @GetMapping
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody User user) {
        // Запрещаем регистрацию с ролью ADMIN
        if ("ADMIN".equals(user.getRole())) {
            return ResponseEntity.badRequest().body("Cannot register as ADMIN");
        }

        if (userRepository.findByUsername(user.getUsername()).isPresent()) {
            return ResponseEntity.badRequest().body("Username already exists");
        }
        if (userRepository.findByEmail(user.getEmail()).isPresent()) {
            return ResponseEntity.badRequest().body("Email already exists");
        }

        // Устанавливаем роль по умолчанию если не указана
        if (user.getRole() == null) {
            user.setRole("TENANT");
        }

        User savedUser = userRepository.save(user);

        // Генерируем JWT токен после успешной регистрации
        String token = jwtUtil.generateToken(savedUser.getUsername());
        AuthResponse response = new AuthResponse(token, savedUser.getUsername(), savedUser.getRole());

        return ResponseEntity.ok(response);
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody User loginRequest) {
        Optional<User> user = userRepository.findByUsername(loginRequest.getUsername());
        if (user.isPresent() && user.get().getPassword().equals(loginRequest.getPassword())) {
            // Генерируем JWT токен
            String token = jwtUtil.generateToken(user.get().getUsername());
            AuthResponse response = new AuthResponse(token, user.get().getUsername(), user.get().getRole());
            return ResponseEntity.ok(response);
        }
        return ResponseEntity.badRequest().body("Invalid credentials");
    }

    @GetMapping("/validate")
    public ResponseEntity<?> validateToken(@RequestHeader("Authorization") String authHeader) {
        try {
            if (authHeader != null && authHeader.startsWith("Bearer ")) {
                String token = authHeader.substring(7);
                if (jwtUtil.validateToken(token)) {
                    String username = jwtUtil.extractUsername(token);
                    Optional<User> user = userRepository.findByUsername(username);
                    if (user.isPresent()) {
                        AuthResponse response = new AuthResponse(token, user.get().getUsername(), user.get().getRole());
                        return ResponseEntity.ok(response);
                    }
                }
            }
            return ResponseEntity.status(401).body("Invalid token");
        } catch (Exception e) {
            return ResponseEntity.status(401).body("Invalid token");
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<User> getUserById(@PathVariable Long id) {
        Optional<User> user = userRepository.findById(id);
        return user.map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<User> updateUser(@PathVariable Long id, @RequestBody User userDetails) {
        Optional<User> user = userRepository.findById(id);
        if (user.isPresent()) {
            User existingUser = user.get();
            existingUser.setEmail(userDetails.getEmail());
            existingUser.setPhone(userDetails.getPhone());
            existingUser.setFullName(userDetails.getFullName());

            // Запрещаем изменение роли на ADMIN через API
            if ("ADMIN".equals(userDetails.getRole()) && !"ADMIN".equals(existingUser.getRole())) {
                return ResponseEntity.badRequest().build();
            }

            // Разрешаем изменение роли только если не на ADMIN
            if (!"ADMIN".equals(userDetails.getRole())) {
                existingUser.setRole(userDetails.getRole());
            }

            User updatedUser = userRepository.save(existingUser);
            return ResponseEntity.ok(updatedUser);
        }
        return ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteUser(@PathVariable Long id) {
        try {
            Optional<User> user = userRepository.findById(id);
            if (!user.isPresent()) {
                return ResponseEntity.notFound().build();
            }

            // Запрещаем удаление администраторов
            if ("ADMIN".equals(user.get().getRole())) {
                return ResponseEntity.badRequest().body("Cannot delete ADMIN user");
            }

            // РУЧНОЕ УДАЛЕНИЕ: сначала удаляем связанные данные
            List<Property> userProperties = propertyRepository.findByUserId(id);
            for (Property property : userProperties) {
                // Удаляем отзывы связанные с этим property
                List<Review> propertyReviews = reviewRepository.findByPropertyId(property.getId());
                reviewRepository.deleteAll(propertyReviews);
                // Удаляем само property
                propertyRepository.delete(property);
            }

            // Удаляем отзывы пользователя
            List<Review> userReviews = reviewRepository.findByUserId(id);
            reviewRepository.deleteAll(userReviews);

            // Теперь удаляем пользователя
            userRepository.deleteById(id);

            return ResponseEntity.ok().build();

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest()
                    .body("Ошибка при удалении пользователя: " + e.getMessage());
        }
    }
}