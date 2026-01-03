package com.store.store.service;

import com.store.store.dto.AuthResponse;
import com.store.store.dto.LoginRequest;
import com.store.store.dto.OtpLoginRequest;
import com.store.store.dto.SignupRequest;
import com.store.store.model.Admin;
import com.store.store.model.User;
import com.store.store.repository.AdminRepository;
import com.store.store.repository.UserRepository;
import com.store.store.security.JwtTokenProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Random;

@Service
public class AuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AdminRepository adminRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtTokenProvider tokenProvider;

    @Autowired
    private AuthenticationManager authenticationManager;

    // Simple OTP storage (in production, use Redis or database)
    private final java.util.Map<String, String> otpStore = new java.util.concurrent.ConcurrentHashMap<>();

    public AuthResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));

        SecurityContextHolder.getContext().setAuthentication(authentication);

        String role = authentication.getAuthorities().iterator().next().getAuthority().replace("ROLE_", "");
        String token = tokenProvider.generateToken(request.getUsername(), role);

        return new AuthResponse(token, request.getUsername(), role);
    }

    public AuthResponse signup(SignupRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new RuntimeException("Username already exists");
        }

        if (request.getPhoneNumber() != null && userRepository.existsByPhoneNumber(request.getPhoneNumber())) {
            throw new RuntimeException("Phone number already exists");
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setPhoneNumber(request.getPhoneNumber());
        user.setEmail(request.getEmail());
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setEnabled(true);

        user = userRepository.save(user);

        // Create cart for user
        com.store.store.model.Cart cart = new com.store.store.model.Cart();
        cart.setUser(user);
        // Cart will be saved when user is saved due to cascade

        String token = tokenProvider.generateToken(user.getUsername(), "USER");
        return new AuthResponse(token, user.getUsername(), "USER");
    }

    public String requestOtp(String phoneNumber) {
        // Generate 6-digit OTP
        String otp = String.format("%06d", new Random().nextInt(999999));
        otpStore.put(phoneNumber, otp);
        
        // In production, send OTP via SMS service
        System.out.println("OTP for " + phoneNumber + ": " + otp);
        
        return otp; // In production, don't return OTP
    }

    public AuthResponse loginWithOtp(OtpLoginRequest request) {
        String storedOtp = otpStore.get(request.getPhoneNumber());
        
        if (storedOtp == null || !storedOtp.equals(request.getOtp())) {
            throw new RuntimeException("Invalid OTP");
        }

        User user = userRepository.findByPhoneNumber(request.getPhoneNumber())
                .orElseThrow(() -> new RuntimeException("User not found"));

        otpStore.remove(request.getPhoneNumber());

        String token = tokenProvider.generateToken(user.getUsername(), "USER");
        return new AuthResponse(token, user.getUsername(), "USER");
    }
}





