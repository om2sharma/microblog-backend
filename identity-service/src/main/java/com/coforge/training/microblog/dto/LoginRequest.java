package com.coforge.training.microblog.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class LoginRequest {

    /**
     * Accept either username or email.
     */
    @NotBlank
    @Size(min = 3, max = 255)
    private String usernameOrEmail;

    @NotBlank
    @Size(min = 8, max = 64)
    private String password;
}