package com.example.managelibary.controler;

import com.example.managelibary.dto.LoginRequest;
import com.example.managelibary.dto.RegisterRequest;
import com.example.managelibary.dto.UpdateProfileRequest;
import com.example.managelibary.jwt.JwtUtil;
import com.example.managelibary.model.User;
import com.example.managelibary.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.HashMap;
import java.util.Map;

@RestController
public class AuthController {

    private final UserService userService;
    private final JwtUtil jwtUtil;
    private final BCryptPasswordEncoder passwordEncoder;

    public AuthController(UserService userService, JwtUtil jwtUtil, BCryptPasswordEncoder passwordEncoder) {
        this.userService = userService;
        this.jwtUtil = jwtUtil;
        this.passwordEncoder = passwordEncoder;
    }


    @PostMapping("/register")
    public ResponseEntity<User> register(@RequestBody RegisterRequest request) {
        return ResponseEntity.ok(userService.register(request));
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, String>> login(@RequestBody LoginRequest request) {
        User user = userService.findByUsername(request.getUsername());
        if (user != null && passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            Map<String, String> tokens = new HashMap<>();
            tokens.put("accessToken", jwtUtil.generateAccessToken(user));
            tokens.put("refreshToken", jwtUtil.generateRefreshToken(user));
            return ResponseEntity.ok(tokens);
        }
        throw new RuntimeException("Thông tin đăng nhập không hợp lệ");
    }

    @GetMapping("/profile")
    public ResponseEntity<User> getProfile(Authentication authentication) {
        User user = userService.findByUsername(authentication.getName());
        return ResponseEntity.ok(user);
    }

    @PutMapping("/profile")
    public ResponseEntity<User> updateProfile(@RequestBody UpdateProfileRequest request, Authentication authentication) {
        User user = userService.findByUsername(authentication.getName());
        user.setEmail(request.getEmail());
        return ResponseEntity.ok(userService.save(user));
    }
}