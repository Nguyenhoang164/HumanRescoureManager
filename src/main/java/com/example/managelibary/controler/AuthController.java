package com.example.managelibary.controler;

import com.example.managelibary.dto.RegisterRequest;
import com.example.managelibary.jwt.JwtUtil;
import com.example.managelibary.model.User;
import com.example.managelibary.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class AuthController {

    private final JwtUtil jwtUtil;
    private final UserService userService;

    public AuthController(JwtUtil jwtUtil, UserService userService) {
        this.jwtUtil = jwtUtil;
        this.userService = userService;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest request) {
        try {
            // Gọi service để xử lý đăng ký
            User user = userService.register(request);

            // Tạo token
            String accessToken = jwtUtil.generateAccessToken(user);
            String refreshToken = jwtUtil.generateRefreshToken(user);

            // Tạo phản hồi
            Map<String, Object> response = new HashMap<>();
            response.put("accessToken", accessToken);
            response.put("refreshToken", refreshToken);
            response.put("email", user.getEmail());
            response.put("role", user.getRoles().iterator().next()); // Lấy role đầu tiên
            response.put("enable", user.isEnabled());
            response.put("accessTokenExpiration", jwtUtil.accessTokenValidity);

            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody User loginRequest) {
        try {
            // Gọi service để tìm user
            User user = userService.findByUsername(loginRequest.getUsername());
            if (user == null || !userService.validatePassword(user, loginRequest.getPassword())) {
                return ResponseEntity.status(401).body("Invalid username or password");
            }

            // Tạo token
            String accessToken = jwtUtil.generateAccessToken(user);
            String refreshToken = jwtUtil.generateRefreshToken(user);

            // Tạo phản hồi
            Map<String, Object> response = new HashMap<>();
            response.put("accessToken", accessToken);
            response.put("refreshToken", refreshToken);
            response.put("email", user.getEmail());
            response.put("role", user.getRoles().iterator().next()); // Lấy role đầu tiên
            response.put("enable", user.isEnabled());
            response.put("accessTokenExpiration", jwtUtil.accessTokenValidity);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Internal server error");
        }
    }

    @PostMapping("/refresh")
    public ResponseEntity<?> refresh(@RequestHeader("Authorization") String refreshToken) {
        try {
            refreshToken = refreshToken.replace("Bearer ", "");
            if (jwtUtil.validateToken(refreshToken)) {
                String username = jwtUtil.getUsernameFromToken(refreshToken);
                User user = userService.findByUsername(username);
                if (user != null) {
                    String newAccessToken = jwtUtil.generateAccessToken(user);
                    Map<String, Object> response = new HashMap<>();
                    response.put("accessToken", newAccessToken);
                    response.put("accessTokenExpiration", jwtUtil.accessTokenValidity);
                    return ResponseEntity.ok(response);
                }
            }
            return ResponseEntity.status(401).body("Invalid refresh token");
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Internal server error");
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(@RequestHeader("Authorization") String accessToken) {
        try {
            accessToken = accessToken.replace("Bearer ", "");
            if (jwtUtil.validateToken(accessToken)) {
                return ResponseEntity.ok("Logged out successfully");
            }
            return ResponseEntity.status(401).body("Invalid access token");
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Internal server error");
        }
    }

    @GetMapping("/profile")
    public ResponseEntity<?> getProfile(@RequestHeader("Authorization") String accessToken) {
        try {
            accessToken = accessToken.replace("Bearer ", "");
            if (jwtUtil.validateToken(accessToken)) {
                String username = jwtUtil.getUsernameFromToken(accessToken);
                User user = userService.findByUsername(username);
                if (user != null) {
                    Map<String, Object> response = new HashMap<>();
                    response.put("email", user.getEmail());
                    response.put("role", user.getRoles().iterator().next());
                    response.put("enable", user.isEnabled());
                    return ResponseEntity.ok(response);
                }
            }
            return ResponseEntity.status(401).body("Invalid access token");
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Internal server error");
        }
    }
}