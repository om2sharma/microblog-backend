package com.coforge.training.microblog.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.*;

import java.io.Serializable;
import java.util.Objects;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
@Embeddable
public class TweetHashtagId implements Serializable {

    /**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	@Column(name = "tweet_id", nullable = false)
    private Long tweetId;

    @Column(name = "hashtag_id", nullable = false)
    private Long hashtagId;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof TweetHashtagId that)) return false;
        return Objects.equals(tweetId, that.tweetId) &&
               Objects.equals(hashtagId, that.hashtagId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(tweetId, hashtagId);
    }
}