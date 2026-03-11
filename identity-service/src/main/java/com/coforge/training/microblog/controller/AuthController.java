package com.coforge.training.microblog.controller;

import com.coforge.training.microblog.dto.LoginRequest;
import com.coforge.training.microblog.dto.SignupRequest;
import com.coforge.training.microblog.dto.UserResponse;
import com.coforge.training.microblog.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    @GetMapping("")
    public String test() {
    	return "MicroBlog";
    }
    
    @PostMapping("/signup")
    public ResponseEntity<UserResponse> signup(@Valid @RequestBody SignupRequest request) {
        return ResponseEntity.ok(authService.signup(request));
    }

    @PostMapping("/login")
    public ResponseEntity<UserResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    /**
     * No JWT/Redis: refresh is a no-op that returns current user info based on X-User-Id header.
     */
    @PostMapping("/refresh-token")
    public ResponseEntity<UserResponse> refresh(HttpServletRequest httpRequest) {
        Long userId = extractUserId(httpRequest);
        return ResponseEntity.ok(authService.refresh(userId));
    }

    @PostMapping("/logout")
    public ResponseEntity<String> logout(HttpServletRequest httpRequest) {
        Long userId = extractUserId(httpRequest); // may be null in this architecture
        authService.logout(userId);
        return ResponseEntity.ok("Logout Successfull");
    }

    private static Long extractUserId(HttpServletRequest req) {
        String hv = req.getHeader("X-User-Id");
        if (hv == null || hv.isBlank()) return null;
        try {
            return Long.parseLong(hv);
        } catch (NumberFormatException ex) {
            return null;
        }
    }
}