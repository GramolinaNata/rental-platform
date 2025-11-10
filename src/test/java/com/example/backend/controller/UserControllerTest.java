package com.example.backend.controller;

import com.example.backend.config.JwtUtil;
import com.example.backend.dto.AuthResponse;
import com.example.backend.model.User;
import com.example.backend.repository.PropertyRepository;
import com.example.backend.repository.ReviewRepository;
import com.example.backend.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class UserControllerTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PropertyRepository propertyRepository;

    @Mock
    private ReviewRepository reviewRepository;

    @Mock
    private JwtUtil jwtUtil;

    @InjectMocks
    private UserController userController;

    private User testUser;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        testUser = new User();
        testUser.setId(1L);
        testUser.setUsername("testuser");
        testUser.setPassword("password123");
        testUser.setEmail("test@example.com");
        testUser.setFullName("Test User");
        testUser.setPhone("+77001234567");
        testUser.setRole("TENANT");
    }

    @Test
    @DisplayName("Should register new user successfully")
    void testRegisterUser() {
        when(userRepository.findByUsername(anyString())).thenReturn(Optional.empty());
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.empty());
        when(userRepository.save(any(User.class))).thenReturn(testUser);
        when(jwtUtil.generateToken(anyString())).thenReturn("mock-jwt-token");

        ResponseEntity<?> response = userController.register(testUser);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody() instanceof AuthResponse);
        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    @DisplayName("Should not register user with existing username")
    void testRegisterUserWithExistingUsername() {
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));

        ResponseEntity<?> response = userController.register(testUser);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Username already exists", response.getBody());
    }

    @Test
    @DisplayName("Should not register user with ADMIN role")
    void testRegisterAdminNotAllowed() {
        testUser.setRole("ADMIN");

        ResponseEntity<?> response = userController.register(testUser);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Cannot register as ADMIN", response.getBody());
    }

    @Test
    @DisplayName("Should login user with correct credentials")
    void testLoginSuccess() {
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(jwtUtil.generateToken("testuser")).thenReturn("mock-jwt-token");

        User loginRequest = new User();
        loginRequest.setUsername("testuser");
        loginRequest.setPassword("password123");

        ResponseEntity<?> response = userController.login(loginRequest);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody() instanceof AuthResponse);
    }

    @Test
    @DisplayName("Should not login with incorrect password")
    void testLoginFailure() {
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));

        User loginRequest = new User();
        loginRequest.setUsername("testuser");
        loginRequest.setPassword("wrongpassword");

        ResponseEntity<?> response = userController.login(loginRequest);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Invalid credentials", response.getBody());
    }

    @Test
    @DisplayName("Should get user by ID")
    void testGetUserById() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));

        ResponseEntity<User> response = userController.getUserById(1L);

        assertTrue(response.getStatusCode().is2xxSuccessful());
        assertNotNull(response.getBody());
        assertEquals("testuser", response.getBody().getUsername());
    }

    @Test
    @DisplayName("Should update user details")
    void testUpdateUser() {
        User updatedDetails = new User();
        updatedDetails.setEmail("newemail@example.com");
        updatedDetails.setPhone("+77002222222");
        updatedDetails.setFullName("New Name");
        updatedDetails.setRole("TENANT");

        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        ResponseEntity<User> response = userController.updateUser(1L, updatedDetails);

        assertTrue(response.getStatusCode().is2xxSuccessful());
        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    @DisplayName("Should not allow changing role to ADMIN")
    void testCannotChangeToAdmin() {
        User updatedDetails = new User();
        updatedDetails.setRole("ADMIN");

        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));

        ResponseEntity<User> response = userController.updateUser(1L, updatedDetails);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
    @DisplayName("Should not delete ADMIN user")
    void testCannotDeleteAdmin() {
        testUser.setRole("ADMIN");
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));

        ResponseEntity<?> response = userController.deleteUser(1L);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertTrue(response.getBody().toString().contains("Cannot delete ADMIN"));
    }
}