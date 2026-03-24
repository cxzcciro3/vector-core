package com.cicero.vector.core.service;

import com.cicero.vector.core.domain.Role;
import com.cicero.vector.core.domain.User;
import com.cicero.vector.core.domain.UserStatus;
import com.cicero.vector.core.dto.auth.AuthResponse;
import com.cicero.vector.core.dto.auth.LoginRequest;
import com.cicero.vector.core.dto.auth.RegisterRequest;
import com.cicero.vector.core.repository.UserRepository;
import com.cicero.vector.core.security.CustomUserDetails;
import com.cicero.vector.core.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final AuthenticationManager authenticationManager;

    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Email already in use");
        }

        User user = User.builder()
                .email(request.getEmail())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .role(Role.ROLE_USER)
                .status(UserStatus.ACTIVE)
                .build();
        userRepository.save(user);

        CustomUserDetails userDetails = new CustomUserDetails(user);
        String jwtToken = jwtUtil.generateToken(userDetails);
        
        return AuthResponse.builder()
                .token(jwtToken)
                .email(user.getEmail())
                .build();
    }

    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new IllegalArgumentException("Invalid email or password"));

        CustomUserDetails userDetails = new CustomUserDetails(user);
        String jwtToken = jwtUtil.generateToken(userDetails);
        
        return AuthResponse.builder()
                .token(jwtToken)
                .email(user.getEmail())
                .build();
    }
    
    // Refresh relies on parsing the existing JWT and generating a new one if valid
    public AuthResponse refresh(String token) {
        String email = jwtUtil.extractUsername(token);
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
                
        CustomUserDetails userDetails = new CustomUserDetails(user);
        
        // Ensure token valid
        if (jwtUtil.isTokenValid(token, userDetails)) {
            String newToken = jwtUtil.generateToken(userDetails);
            return AuthResponse.builder()
                    .token(newToken)
                    .email(user.getEmail())
                    .build();
        }
        throw new IllegalArgumentException("Invalid token");
    }
}
