
package com.coforge.training.microblog.controller;

import com.coforge.training.microblog.dto.UserResponse;
import com.coforge.training.microblog.exception.BadRequestException;
import com.coforge.training.microblog.model.User;
import com.coforge.training.microblog.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.Instant;
import java.util.Map;


@RestController
@RequiredArgsConstructor
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    @GetMapping("/{userId}")
    public ResponseEntity<UserResponse> getUser(@PathVariable Long userId) {
        User u = userService.getById(userId);
        return ResponseEntity.ok(toResponse(u));
    }

    /**
     * Allow updating only your own profile (compare with X-User-Id header).
     * Using inline Update DTO to avoid creating extra files as per your request.
     */
    @PutMapping("/{userId}")
    public ResponseEntity<UserResponse> updateUser(
            @PathVariable Long userId,
            @RequestBody UpdateUserRequest req,
            HttpServletRequest httpRequest
    ) {
        Long currentUserId = extractUserId(httpRequest);
        if (currentUserId == null || !userId.equals(currentUserId)) {
            throw new BadRequestException("You can only update your own profile");
        }

        User updated = userService.updateProfile(userId, req.getFullName(), req.getBio());
        return ResponseEntity.ok(toResponse(updated));
    }

    @PostMapping("/{userId}/avatar")
    public ResponseEntity<Void> uploadAvatar(
            @PathVariable Long userId,
            @RequestParam("file") MultipartFile file,
            HttpServletRequest httpRequest
    ) {
        Long currentUserId = extractUserId(httpRequest);
        if (currentUserId == null || !userId.equals(currentUserId)) {
            throw new BadRequestException("You can only change your own avatar");
        }
        userService.uploadAvatar(userId, file);
        return ResponseEntity.noContent().build();
//        return ResponseEntity.ok(Map.of("profileImage", url));
    }
    

    @GetMapping("/{userId}/avatar")
    public ResponseEntity<byte[]> readAvatar(@PathVariable Long userId) {
        byte[] data = userService.readAvatarBytes(userId);
        MediaType ct = detectImageType(data);

        return ResponseEntity
                .ok()
                .contentType(ct)
                .cacheControl(CacheControl.noCache())
                .header("Content-Disposition", "inline")
                .body(data);
    }

	// Detect MIME type from header bytes
	private MediaType detectImageType(byte[] bytes) {
	    if (bytes.length >= 12) {
	        // PNG = 89 50 4E 47
	        if ((bytes[0] & 0xFF) == 0x89 &&
	            bytes[1] == 0x50 && bytes[2] == 0x4E && bytes[3] == 0x47) {
	            return MediaType.IMAGE_PNG;
	        }

	        // JPEG = FF D8 FF
	        if ((bytes[0] & 0xFF) == 0xFF &&
	            (bytes[1] & 0xFF) == 0xD8 &&
	            (bytes[2] & 0xFF) == 0xFF) {
	            return MediaType.IMAGE_JPEG;
	        }

	        // GIF = GIF87a / GIF89a
	        if (bytes[0] == 'G' && bytes[1] == 'I' && bytes[2] == 'F') {
	            return MediaType.IMAGE_GIF;
	        }

	        // WEBP = RIFFxxxxWEBP
	        if (bytes[0] == 'R' && bytes[1] == 'I' && bytes[2] == 'F' && bytes[3] == 'F'
	                && bytes[8] == 'W' && bytes[9] == 'E' && bytes[10] == 'B' && bytes[11] == 'P') {
	            return MediaType.parseMediaType("image/webp");
	        }
	    }
	    return MediaType.APPLICATION_OCTET_STREAM; // fallback (rare)
	}

    @GetMapping("/{userId}/stats")
    public ResponseEntity<Map<String, Long>> getStats(@PathVariable Long userId) {
        Map<String, Long> stats = userService.getUserStats(userId);
        return ResponseEntity.ok(stats);
    }

    // --- helpers & inline DTOs ---

    private static UserResponse toResponse(User u) {
    	return UserResponse.builder()
                .id(u.getId())
                .fullName(u.getFullName())
                .username(u.getUsername())
                .email(u.getEmail())
                .bio(u.getBio())
                .profileImage("http://localhost:8080/api/users/" + u.getId() + "/avatar")
                .createdAt(u.getCreatedAt() != null ? u.getCreatedAt() : Instant.now())
                .build();
    }

    private static Long extractUserId(HttpServletRequest req) {
        String hv = req.getHeader("X-User-Id");
        if (hv == null || hv.isBlank()) return null;
        try { return Long.parseLong(hv); } catch (NumberFormatException ex) { return null; }
    }

    @Data
    public static class UpdateUserRequest {
        @Size(min = 2, max = 100)
        private String fullName;

        @Size(max = 160)
        private String bio;
    }
}