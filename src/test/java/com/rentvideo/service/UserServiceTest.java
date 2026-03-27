package com.rentvideo.service;

import com.rentvideo.dto.AuthRequest;
import com.rentvideo.dto.AuthResponse;
import com.rentvideo.dto.RegisterRequest;
import com.rentvideo.entity.User;
import com.rentvideo.entity.UserRole;
import com.rentvideo.exception.DuplicateEmailException;
import com.rentvideo.exception.ResourceNotFoundException;
import com.rentvideo.repository.UserRepository;
import com.rentvideo.security.JwtTokenProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {
    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtTokenProvider tokenProvider;

    @InjectMocks
    private UserService userService;

    private RegisterRequest registerRequest;
    private AuthRequest authRequest;
    private User user;

    @BeforeEach
    void setUp() {
        registerRequest = new RegisterRequest("test@email.com", "password123", "John", "Doe", UserRole.CUSTOMER);
        authRequest = new AuthRequest("test@email.com", "password123");
        user = User.builder()
                .id(1L)
                .email("test@email.com")
                .password("hashedPassword")
                .firstName("John")
                .lastName("Doe")
                .role(UserRole.CUSTOMER)
                .build();
    }

    @Test
    void testRegisterSuccess() {
        when(userRepository.existsByEmail("test@email.com")).thenReturn(false);
        when(passwordEncoder.encode("password123")).thenReturn("hashedPassword");
        when(userRepository.save(any(User.class))).thenReturn(user);
        when(tokenProvider.generateToken("test@email.com", "CUSTOMER")).thenReturn("token123");

        AuthResponse response = userService.register(registerRequest);

        assertNotNull(response);
        assertEquals("test@email.com", response.getEmail());
        assertEquals("CUSTOMER", response.getRole());
        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    void testRegisterDuplicateEmail() {
        when(userRepository.existsByEmail("test@email.com")).thenReturn(true);

        assertThrows(DuplicateEmailException.class, () -> userService.register(registerRequest));
    }

    @Test
    void testLoginSuccess() {
        when(userRepository.findByEmail("test@email.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("password123", "hashedPassword")).thenReturn(true);
        when(tokenProvider.generateToken("test@email.com", "CUSTOMER")).thenReturn("token123");

        AuthResponse response = userService.login(authRequest);

        assertNotNull(response);
        assertEquals("test@email.com", response.getEmail());
        assertEquals("token123", response.getToken());
    }

    @Test
    void testLoginUserNotFound() {
        when(userRepository.findByEmail("test@email.com")).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> userService.login(authRequest));
    }

    @Test
    void testLoginInvalidPassword() {
        when(userRepository.findByEmail("test@email.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("password123", "hashedPassword")).thenReturn(false);

        assertThrows(ResourceNotFoundException.class, () -> userService.login(authRequest));
    }
}
