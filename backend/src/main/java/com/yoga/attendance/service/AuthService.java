package com.yoga.attendance.service;

import com.yoga.attendance.dto.*;
import com.yoga.attendance.entity.User;
import com.yoga.attendance.repository.UserRepository;
import com.yoga.attendance.repository.AttendanceRepository;
import com.yoga.attendance.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
@RequiredArgsConstructor
public class AuthService {
    
    private final UserRepository userRepository;
    private final AttendanceRepository attendanceRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final EmailService emailService;
    
    public Map<String, Object> login(LoginRequest request) {
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new RuntimeException("Invalid credentials"));
        
        System.out.println("Login attempt - Username: " + request.getUsername());
        System.out.println("Password from request: " + request.getPassword());
        System.out.println("Password from DB: " + user.getPassword());
        System.out.println("Password matches: " + passwordEncoder.matches(request.getPassword(), user.getPassword()));
        
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new RuntimeException("Invalid credentials");
        }
        
        String token = jwtUtil.generateToken(user.getUsername(), user.getRole().name());
        
        Map<String, Object> response = new HashMap<>();
        response.put("token", token);
        response.put("role", user.getRole().name());
        response.put("username", user.getUsername());
        response.put("name", user.getName());
        response.put("level", user.getLevel());
        
        return response;
    }
    
    public Map<String, String> register(RegisterRequest request) {
        try {
            System.out.println("\n========== REGISTRATION ATTEMPT ==========");
            System.out.println("Name: " + request.getName());
            System.out.println("Username: " + request.getUsername());
            System.out.println("Email: " + request.getEmail());
            System.out.println("Phone: " + request.getPhone());
            
            // Validate required fields
            if (request.getName() == null || request.getName().trim().isEmpty()) {
                throw new RuntimeException("Name is required");
            }
            if (request.getUsername() == null || request.getUsername().trim().isEmpty()) {
                throw new RuntimeException("Username is required");
            }
            if (request.getEmail() == null || request.getEmail().trim().isEmpty()) {
                throw new RuntimeException("Email is required");
            }
            if (request.getPhone() == null || request.getPhone().trim().isEmpty()) {
                throw new RuntimeException("Phone is required");
            }
            if (request.getPassword() == null || request.getPassword().trim().isEmpty()) {
                throw new RuntimeException("Password is required");
            }
            
            if (userRepository.existsByUsername(request.getUsername())) {
                System.out.println("ERROR: Username already exists");
                throw new RuntimeException("Username already exists");
            }
            
            if (userRepository.existsByEmail(request.getEmail())) {
                System.out.println("ERROR: Email already exists");
                throw new RuntimeException("Email already exists");
            }
            
            User user = new User();
            user.setName(request.getName());
            user.setUsername(request.getUsername());
            user.setEmail(request.getEmail());
            user.setPhone(request.getPhone());
            user.setPassword(passwordEncoder.encode(request.getPassword()));
            user.setRole(User.Role.USER);
            user.setLevel(1);
            user.setMonthsCompleted(0);
            user.setCreatedAt(java.time.LocalDateTime.now());
            
            User savedUser = userRepository.save(user);
            
            System.out.println("SUCCESS: User registered with ID: " + savedUser.getId());
            System.out.println("========================================\n");
            
            return Map.of("message", "Registration successful");
        } catch (Exception e) {
            System.out.println("ERROR during registration: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }
    
    public Map<String, String> forgotPassword(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Email not found"));
        
        String resetToken = UUID.randomUUID().toString();
        user.setResetToken(resetToken);
        user.setResetTokenExpiry(java.time.LocalDateTime.now().plusHours(1));
        userRepository.save(user);
        
        emailService.sendPasswordResetEmail(user.getEmail(), resetToken);
        
        return Map.of("message", "Password reset link sent to email");
    }
    
    public Map<String, String> resetPassword(String token, String newPassword) {
        User user = userRepository.findByResetToken(token)
                .orElseThrow(() -> new RuntimeException("Invalid or expired token"));
        
        if (user.getResetTokenExpiry().isBefore(java.time.LocalDateTime.now())) {
            throw new RuntimeException("Token expired");
        }
        
        user.setPassword(passwordEncoder.encode(newPassword));
        user.setResetToken(null);
        user.setResetTokenExpiry(null);
        userRepository.save(user);
        
        return Map.of("message", "Password reset successful");
    }
    
    public Map<String, String> deleteUser(String username) {
        if ("admin".equals(username)) {
            throw new RuntimeException("Cannot delete admin user");
        }
        
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        // Delete attendance records first (cascade should handle this, but being explicit)
        attendanceRepository.deleteByUser(user);
        
        // Delete the user
        userRepository.delete(user);
        
        System.out.println("\n========== USER DELETED ==========");
        System.out.println("Username: " + username);
        System.out.println("Deleted At: " + java.time.LocalDateTime.now());
        System.out.println("=================================\n");
        
        return Map.of("message", "User deleted successfully");
    }
    
    public Map<String, Object> testDatabase() {
        long userCount = userRepository.count();
        boolean adminExists = userRepository.existsByUsername("admin");
        
        System.out.println("\n========== DATABASE TEST ==========");
        System.out.println("Total users in DB: " + userCount);
        System.out.println("Admin exists: " + adminExists);
        System.out.println("==================================\n");
        
        Map<String, Object> result = new HashMap<>();
        result.put("userCount", userCount);
        result.put("adminExists", adminExists);
        result.put("databaseConnected", true);
        return result;
    }
}
