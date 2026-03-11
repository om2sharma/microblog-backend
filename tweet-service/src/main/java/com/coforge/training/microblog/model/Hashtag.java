package com.coforge.training.microblog.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
@Entity
@Table(
    name = "hashtags",
    uniqueConstraints = @UniqueConstraint(name = "uq_hashtags_name", columnNames = "name")
)
public class Hashtag {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "hashtag_id")
    private Long id;

    @NotBlank
    @Size(min = 1, max = 100)
    @Pattern(regexp = "^[a-z0-9_]+$", message = "Hashtag must be lowercase alphanumeric or underscore")
    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @PrePersist @PreUpdate
    void normalize() {
        if (name != null) name = name.toLowerCase();
    }
}