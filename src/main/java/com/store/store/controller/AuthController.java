package com.store.store.controller;

import com.store.store.dto.AuthResponse;
import com.store.store.dto.LoginRequest;
import com.store.store.dto.OtpLoginRequest;
import com.store.store.dto.SignupRequest;
import com.store.store.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    @Autowired
    private AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/signup")
    public ResponseEntity<AuthResponse> signup(@RequestBody SignupRequest request) {
        return ResponseEntity.ok(authService.signup(request));
    }

    @PostMapping("/otp/request")
    public ResponseEntity<String> requestOtp(@RequestParam String phoneNumber) {
        String otp = authService.requestOtp(phoneNumber);
        return ResponseEntity.ok("OTP sent"); // In production, don't return OTP
    }

    @PostMapping("/otp/login")
    public ResponseEntity<AuthResponse> loginWithOtp(@RequestBody OtpLoginRequest request) {
        return ResponseEntity.ok(authService.loginWithOtp(request));
    }
}





