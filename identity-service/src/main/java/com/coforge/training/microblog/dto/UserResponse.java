package com.coforge.training.microblog.dto;

import lombok.Builder;
import lombok.Value;

import java.time.Instant;

@Value
@Builder
public class UserResponse {
    Long id;
    String fullName;
    String username;
    String email;
    String bio;
    String profileImage;
    Instant createdAt;
}