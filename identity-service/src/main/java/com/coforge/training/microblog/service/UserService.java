package com.coforge.training.microblog.service;

import com.coforge.training.microblog.exception.BadRequestException;
import com.coforge.training.microblog.exception.ResourceNotFoundException;
import com.coforge.training.microblog.model.User;
import com.coforge.training.microblog.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class UserService {

	private final UserRepository userRepository;

	public User getById(Long userId) {
		return userRepository.findById(userId)
				.orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));
	}

	@Transactional
	public User updateProfile(Long userId, String fullName, String bio) {
		User user = getById(userId);
		if (fullName != null) {
			String fn = fullName.trim();
			if (fn.length() < 2 || fn.length() > 100) {
				throw new BadRequestException("fullName must be between 2 and 100 chars");
			}
			user.setFullName(fn);
		}
		if (bio != null) {
			String b = bio.trim();
			if (b.length() > 160) {
				throw new BadRequestException("bio must be <= 160 chars");
			}
			user.setBio(b);
		}
		return userRepository.save(user);
	}

	/**
	 * Saves file path into users.profile_image.
	 */
	@Transactional
    public void uploadAvatar(Long userId, MultipartFile file) {
        if (file == null || file.isEmpty())   throw new BadRequestException("Avatar file is required");
        if (file.getContentType() == null || !file.getContentType().startsWith("image/")) {
            throw new BadRequestException("Only image files are allowed");
        }
        if (file.getSize() > (2 * 1024 * 1024)) { // 2MB
            throw new BadRequestException("Avatar file must be <= 2MB");
        }

        User user = getById(userId);
        try {
            user.setProfileImage(file.getBytes());    // ✅ BLOB write
        } catch (IOException e) {
            throw new BadRequestException("Failed to read avatar bytes: " + e.getMessage());
        }
        userRepository.save(user);
    }
	
	public byte[] readAvatarBytes(Long userId) {
	    User u = getById(userId);
	    byte[] data = u.getProfileImage();

	    // fallback if empty/null
	    if (data == null || data.length == 0) {
	        try (InputStream is = new ClassPathResource("static/images/avatar.webp").getInputStream()) {
	            return is.readAllBytes();
	        } catch (IOException e) {
	            throw new BadRequestException("Could not load default avatar");
	        }
	    }
	    return data;
	}

	public Map<String, Long> getUserStats(Long userId) {
		// In this architecture (no Feign calls), return zeros as placeholders.
		// Integrate with social-service & tweet-service later.
		return Map.of("tweets", 0L, "followers", 0L, "following", 0L);
	}
	
}