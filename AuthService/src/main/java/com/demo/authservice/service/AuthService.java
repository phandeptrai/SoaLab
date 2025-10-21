package com.demo.authservice.service;

import com.demo.authservice.dto.AuthResponse;
import com.demo.authservice.dto.LoginRequest;
import com.demo.authservice.dto.RefreshTokenRequest;
import com.demo.authservice.dto.RegisterRequest;
import com.demo.authservice.model.User;
import com.demo.authservice.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {
    
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    
    // Mock data - sẽ thay thế bằng MongoDB thật sau này
    private final List<User> mockUsers = new ArrayList<>();
    
    @PostConstruct
    public void initMockData() {
        mockUsers.addAll(List.of(
            new User("1", "admin", "admin@example.com", "admin123", 
                    passwordEncoder.encode("1adminadmin123"), LocalDateTime.now(), LocalDateTime.now()),
            new User("2", "user1", "user1@example.com", "user123", 
                    passwordEncoder.encode("2user1user123"), LocalDateTime.now(), LocalDateTime.now())
        ));
    }
    
    public AuthResponse register(RegisterRequest request) {
        // Kiểm tra username và email đã tồn tại chưa (sử dụng mock data)
        if (mockUsers.stream().anyMatch(u -> u.getUsername().equals(request.getUsername()))) {
            throw new RuntimeException("Username already exists");
        }
        if (mockUsers.stream().anyMatch(u -> u.getEmail().equals(request.getEmail()))) {
            throw new RuntimeException("Email already exists");
        }
        
        // Tạo user mới
        User user = new User();
        user.setId(UUID.randomUUID().toString());
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        
        // Hash password theo format: hash(id + username + password)
        String hashInput = user.getId() + user.getUsername() + request.getPassword();
        user.setHashedPassword(passwordEncoder.encode(hashInput));
        
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());
        
        // Lưu vào mock data (sẽ thay bằng MongoDB sau)
        mockUsers.add(user);
        
        // Tạo JWT token
        String token = jwtService.generateToken(user.getUsername());
        
        log.info("User registered successfully: {}", user.getUsername());
        
        return new AuthResponse(token, "Bearer", user.getUsername(), user.getEmail());
    }
    
    public AuthResponse login(LoginRequest request) {
        // Tìm user trong mock data
        Optional<User> userOpt = mockUsers.stream()
            .filter(u -> u.getUsername().equals(request.getUsername()))
            .findFirst();
            
        if (userOpt.isEmpty()) {
            throw new RuntimeException("Invalid username or password");
        }
        
        User user = userOpt.get();
        
        // Verify password
        String hashInput = user.getId() + user.getUsername() + request.getPassword();
        if (!passwordEncoder.matches(hashInput, user.getHashedPassword())) {
            throw new RuntimeException("Invalid username or password");
        }
        
        // Tạo JWT token
        String token = jwtService.generateToken(user.getUsername());
        
        log.info("User logged in successfully: {}", user.getUsername());
        
        return new AuthResponse(token, "Bearer", user.getUsername(), user.getEmail());
    }
    
    public AuthResponse refreshToken(RefreshTokenRequest request) {
        // Validate refresh token và tạo token mới
        if (jwtService.validateToken(request.getRefreshToken())) {
            String username = jwtService.extractUsername(request.getRefreshToken());
            String newToken = jwtService.generateToken(username);
            
            // Tìm user để lấy email
            Optional<User> userOpt = mockUsers.stream()
                .filter(u -> u.getUsername().equals(username))
                .findFirst();
                
            if (userOpt.isPresent()) {
                User user = userOpt.get();
                return new AuthResponse(newToken, "Bearer", user.getUsername(), user.getEmail());
            }
        }
        
        throw new RuntimeException("Invalid refresh token");
    }
    
    public boolean validateToken(String token) {
        return jwtService.validateToken(token);
    }
    
    public String extractUsername(String token) {
        return jwtService.extractUsername(token);
    }
}
