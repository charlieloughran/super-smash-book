package com.makersacademy.acebook.model;

import jakarta.persistence.*;

import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "POSTS")
public class Post {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String content;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "image", nullable = true)
    private String image;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    public Post() {}

    public Post(String content) {
        this.content = content;

    }
    // Builds the photo URL using the user's ID and image filename.
    // Returns null if either is missing. @Transient keeps the URL out of the database.
    @Transient
    public String getImagePath() {
        if (image == null || user == null) return null;

        return "/user-photos/" + user.getId() + "/" + image;
    }

}
