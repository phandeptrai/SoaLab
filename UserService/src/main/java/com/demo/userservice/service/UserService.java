package com.demo.userservice.service;

import com.demo.userservice.dto.UserRequest;
import com.demo.userservice.dto.UserResponse;
import com.demo.userservice.model.User;
import com.demo.userservice.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {
    
    private final UserRepository userRepository;
    
    // Mock data - sẽ thay thế bằng MongoDB thật sau này
    private final List<User> mockUsers = List.of(
        new User("1", "admin", "admin@example.com", "123 Admin St", "0123456789", 
                "https://example.com/admin-avatar.jpg", LocalDateTime.now(), LocalDateTime.now()),
        new User("2", "user1", "user1@example.com", "456 User Ave", "0987654321", 
                "https://example.com/user1-avatar.jpg", LocalDateTime.now(), LocalDateTime.now())
    );
    
    public List<UserResponse> getAllUsers() {
        log.info("Getting all users");
        return mockUsers.stream()
            .map(this::convertToResponse)
            .collect(Collectors.toList());
    }
    
    public UserResponse getUserById(String id) {
        log.info("Getting user by id: {}", id);
        Optional<User> userOpt = mockUsers.stream()
            .filter(u -> u.getId().equals(id))
            .findFirst();
            
        if (userOpt.isEmpty()) {
            throw new RuntimeException("User not found with id: " + id);
        }
        
        return convertToResponse(userOpt.get());
    }
    
    public UserResponse createUser(UserRequest request) {
        log.info("Creating user: {}", request.getUsername());
        
        // Kiểm tra username và email đã tồn tại chưa
        if (mockUsers.stream().anyMatch(u -> u.getUsername().equals(request.getUsername()))) {
            throw new RuntimeException("Username already exists");
        }
        if (mockUsers.stream().anyMatch(u -> u.getEmail().equals(request.getEmail()))) {
            throw new RuntimeException("Email already exists");
        }
        
        User user = new User();
        user.setId(UUID.randomUUID().toString());
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setAddress(request.getAddress());
        user.setPhone(request.getPhone());
        user.setAvatar(request.getAvatar());
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());
        
        mockUsers.add(user);
        
        log.info("User created successfully: {}", user.getUsername());
        return convertToResponse(user);
    }
    
    public UserResponse updateUser(String id, UserRequest request) {
        log.info("Updating user: {}", id);
        
        Optional<User> userOpt = mockUsers.stream()
            .filter(u -> u.getId().equals(id))
            .findFirst();
            
        if (userOpt.isEmpty()) {
            throw new RuntimeException("User not found with id: " + id);
        }
        
        User user = userOpt.get();
        
        // Kiểm tra username và email đã tồn tại chưa (trừ user hiện tại)
        if (mockUsers.stream().anyMatch(u -> !u.getId().equals(id) && u.getUsername().equals(request.getUsername()))) {
            throw new RuntimeException("Username already exists");
        }
        if (mockUsers.stream().anyMatch(u -> !u.getId().equals(id) && u.getEmail().equals(request.getEmail()))) {
            throw new RuntimeException("Email already exists");
        }
        
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setAddress(request.getAddress());
        user.setPhone(request.getPhone());
        user.setAvatar(request.getAvatar());
        user.setUpdatedAt(LocalDateTime.now());
        
        log.info("User updated successfully: {}", user.getUsername());
        return convertToResponse(user);
    }
    
    public void deleteUser(String id) {
        log.info("Deleting user: {}", id);
        
        boolean removed = mockUsers.removeIf(u -> u.getId().equals(id));
        
        if (!removed) {
            throw new RuntimeException("User not found with id: " + id);
        }
        
        log.info("User deleted successfully: {}", id);
    }
    
    private UserResponse convertToResponse(User user) {
        return new UserResponse(
            user.getId(),
            user.getUsername(),
            user.getEmail(),
            user.getAddress(),
            user.getPhone(),
            user.getAvatar(),
            user.getCreatedAt().toString(),
            user.getUpdatedAt().toString()
        );
    }
}
