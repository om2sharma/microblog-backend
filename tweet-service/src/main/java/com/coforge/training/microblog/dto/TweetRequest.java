package com.coforge.training.microblog.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class TweetRequest {

    @NotBlank
    @Size(min = 1, max = 280)
    private String content;

    // Optional: for replies/threads
    private Long parentTweetId;
}