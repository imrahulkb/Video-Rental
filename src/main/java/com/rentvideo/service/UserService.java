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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtTokenProvider tokenProvider;

    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateEmailException("Email already registered: " + request.getEmail());
        }

        UserRole role = request.getRole() != null ? request.getRole() : UserRole.CUSTOMER;

        User user = User.builder()
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .role(role)
                .build();

        userRepository.save(user);

        String token = tokenProvider.generateToken(user.getEmail(), user.getRole().toString());

        return new AuthResponse(token, user.getEmail(), user.getRole().toString(), 
                "User registered successfully");
    }

    public AuthResponse login(AuthRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + request.getEmail()));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new ResourceNotFoundException("Invalid email or password");
        }

        String token = tokenProvider.generateToken(user.getEmail(), user.getRole().toString());

        return new AuthResponse(token, user.getEmail(), user.getRole().toString(), 
                "Login successful");
    }

    public User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));
    }
}
