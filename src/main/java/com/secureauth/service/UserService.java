package com.secureauth.service;

import com.secureauth.model.User;
import com.secureauth.model.Session;
import com.secureauth.repository.UserRepository;
import com.secureauth.repository.SessionRepository;
import com.secureauth.dto.RegisterRequest;
import com.secureauth.dto.UpdateProfileRequest;
import com.secureauth.dto.UserResponse;
import com.secureauth.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.Random;
import java.util.UUID;

@Service
public class UserService {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private SessionRepository sessionRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Autowired
    private EncryptionService encryptionService;
    
    @Autowired
    private EmailService emailService;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @Transactional
    public void registerUser(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already registered");
        }
        
        User user = new User();
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        
        // Encrypt phone number if provided
        if (request.getPhoneNumber() != null && !request.getPhoneNumber().isEmpty()) {
            user.setPhoneNumber(encryptionService.encrypt(request.getPhoneNumber()));
        }
        
        // Generate email confirmation token
        String confirmationToken = UUID.randomUUID().toString();
        user.setEmailConfirmationToken(confirmationToken);
        
        userRepository.save(user);
        
        // Send confirmation email
        emailService.sendEmailConfirmation(user.getEmail(), confirmationToken);
    }
    
    @Transactional
    public void confirmEmail(String token) {
        User user = userRepository.findByEmailConfirmationToken(token)
                .orElseThrow(() -> new RuntimeException("Invalid confirmation token"));
        
        user.setEmailConfirmed(true);
        user.setEmailConfirmationToken(null);
        userRepository.save(user);
    }
    
    @Transactional
    public void initiateLogin(String email, String password) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Invalid credentials"));
        
        if (!user.getEmailConfirmed()) {
            throw new RuntimeException("Please confirm your email before logging in");
        }
        
        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new RuntimeException("Invalid credentials");
        }
        
        // Generate 2FA code
        String code = String.format("%06d", new Random().nextInt(999999));
        user.setTwoFactorCode(passwordEncoder.encode(code));
        user.setTwoFactorCodeExpiry(LocalDateTime.now().plusMinutes(10));
        userRepository.save(user);
        
        // Send 2FA code via email
        emailService.send2FACode(email, code);
    }
    
    @Transactional
    public String verify2FA(String email, String code) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        if (user.getTwoFactorCode() == null || user.getTwoFactorCodeExpiry() == null) {
            throw new RuntimeException("No 2FA code found. Please login again.");
        }
        
        if (LocalDateTime.now().isAfter(user.getTwoFactorCodeExpiry())) {
            throw new RuntimeException("2FA code has expired. Please login again.");
        }
        
        if (!passwordEncoder.matches(code, user.getTwoFactorCode())) {
            throw new RuntimeException("Invalid 2FA code");
        }
        
        // Clear 2FA code
        user.setTwoFactorCode(null);
        user.setTwoFactorCodeExpiry(null);
        userRepository.save(user);
        
        // Generate JWT token
        String token = jwtUtil.generateToken(email);
        
        // Create session
        Session session = new Session();
        session.setUser(user);
        session.setToken(token);
        session.setExpiresAt(LocalDateTime.now().plusDays(1));
        sessionRepository.save(session);
        
        return token;
    }
    
    @Transactional
    public void resend2FA(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        // Generate new 2FA code
        String code = String.format("%06d", new Random().nextInt(999999));
        user.setTwoFactorCode(passwordEncoder.encode(code));
        user.setTwoFactorCodeExpiry(LocalDateTime.now().plusMinutes(10));
        userRepository.save(user);
        
        // Send 2FA code via email
        emailService.send2FACode(email, code);
    }
    
    public UserResponse getUserProfile(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        UserResponse response = new UserResponse();
        response.setFirstName(user.getFirstName());
        response.setLastName(user.getLastName());
        response.setEmail(user.getEmail());
        
        // Decrypt phone number if exists
        if (user.getPhoneNumber() != null) {
            response.setPhoneNumber(encryptionService.decrypt(user.getPhoneNumber()));
        }
        
        response.setEmailConfirmed(user.getEmailConfirmed());
        response.setCreatedAt(user.getCreatedAt());
        
        return response;
    }
    
    @Transactional
    public void updateProfile(String email, UpdateProfileRequest request) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        if (request.getFirstName() != null) {
            user.setFirstName(request.getFirstName());
        }
        
        if (request.getLastName() != null) {
            user.setLastName(request.getLastName());
        }
        
        if (request.getPhoneNumber() != null) {
            user.setPhoneNumber(encryptionService.encrypt(request.getPhoneNumber()));
        }
        
        // Update password if provided
        if (request.getNewPassword() != null && !request.getNewPassword().isEmpty()) {
            if (request.getCurrentPassword() == null) {
                throw new RuntimeException("Current password is required to change password");
            }
            
            if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPassword())) {
                throw new RuntimeException("Current password is incorrect");
            }
            
            user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        }
        
        userRepository.save(user);
    }
    
    @Transactional
    public void logout(String token) {
        sessionRepository.findByToken(token)
                .ifPresent(session -> sessionRepository.delete(session));
    }
    
    public User getUserByToken(String token) {
        Session session = sessionRepository.findByToken(token)
                .orElseThrow(() -> new RuntimeException("Invalid session"));
        
        if (LocalDateTime.now().isAfter(session.getExpiresAt())) {
            sessionRepository.delete(session);
            throw new RuntimeException("Session expired");
        }
        
        return session.getUser();
    }
}
