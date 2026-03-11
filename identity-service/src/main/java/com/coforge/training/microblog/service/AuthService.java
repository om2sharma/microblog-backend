package com.coforge.training.microblog.service;

import com.coforge.training.microblog.dto.LoginRequest;
import com.coforge.training.microblog.dto.SignupRequest;
import com.coforge.training.microblog.dto.UserResponse;
import com.coforge.training.microblog.exception.BadRequestException;
import com.coforge.training.microblog.exception.ConflictException;
import com.coforge.training.microblog.exception.UnauthorizedException;
import com.coforge.training.microblog.model.User;
import com.coforge.training.microblog.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

import java.io.IOException;
import java.io.InputStream;

import org.springframework.core.io.ClassPathResource;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;

    // You can also @Bean this in a config class if you prefer
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Transactional
    public UserResponse signup(SignupRequest req) {
        final String username = req.getUsername().trim();
        final String email = req.getEmail().trim().toLowerCase();

        if (userRepository.existsByUsername(username)) {
            throw new ConflictException("Username already taken");
        }
        if (userRepository.existsByEmail(email)) {
            throw new ConflictException("Email already registered");
        }
        if (username.contains(" ")) {
            throw new BadRequestException("Username cannot contain spaces");
        }

        User user = User.builder()
                .fullName(req.getFullName().trim())
                .username(username)
                .email(email)
                .password(passwordEncoder.encode(req.getPassword()))
                .profileImage(loadDefaultAvatarBytes())
                .build();

        user = userRepository.save(user);
        return toResponse(user);
    }

    public UserResponse login(LoginRequest req) {
        String identifier = req.getUsernameOrEmail().trim();

        User user = identifier.contains("@")
                ? userRepository.findByEmail(identifier.toLowerCase())
                    .orElseThrow(() -> new UnauthorizedException("Invalid credentials"))
                : userRepository.findByUsername(identifier)
                    .orElseThrow(() -> new UnauthorizedException("Invalid credentials"));

        if (!passwordEncoder.matches(req.getPassword(), user.getPassword())) {
            throw new UnauthorizedException("Invalid credentials");
        }

        // Angular will store id/username; no server session
        return toResponse(user);
    }

    /**
     * "Refresh" without JWT/Redis:
     * Treat as a no-op that returns current user info based on provided userId.
     */
    public UserResponse refresh(Long userId) {
        if (userId == null) {
            throw new UnauthorizedException("Missing user identity");
        }
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UnauthorizedException("User not found for refresh"));
        return toResponse(user);
    }

    /**
     * No server session to invalidate in this architecture.
     * Keep as no-op for symmetry.
     */
    public void logout(Long userId) {
        // No state to clear on server side.
    }

    private static UserResponse toResponse(User u) {
        return UserResponse.builder()
                .id(u.getId())
                .fullName(u.getFullName())
                .username(u.getUsername())
                .email(u.getEmail())
                .bio(u.getBio())
                .profileImage("http://localhost:8080/api/users/" + u.getId() + "/avatar")
                .createdAt(u.getCreatedAt())
                .build();
    }

	private byte[] loadDefaultAvatarBytes() {
        try (InputStream is = new ClassPathResource("static/images/avatar.webp").getInputStream()) {
            return is.readAllBytes();
        } catch (IOException e) {
            // Avoid failing signup if the file is missing; store empty as last resort.
            return new byte[0];
        }
    }

}