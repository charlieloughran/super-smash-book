package com.makersacademy.acebook.model;

import jakarta.persistence.*;

import lombok.*;
import lombok.ToString;
import java.util.ArrayList;
import java.util.List;
import org.hibernate.annotations.CreationTimestamp;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.Optional;

@Data
@Entity
@Table(name = "POSTS")
@Getter
@Setter
@NoArgsConstructor
public class Post {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String content;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "image", nullable = true, length = 500)
    private String image;

    @Column(name = "video", nullable = true, length = 500)
    private String video;

    @Column(name = "edited", nullable = false)
    private boolean edited = false;

    @ManyToOne
    @JoinColumn(name = "user_id")
    // Added this to avoid infinite loop when printing a user as text
    @ToString.Exclude
    // Same as above
    @EqualsAndHashCode.Exclude
    private User user;

    @OneToMany(mappedBy = "post")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude

    private List<Like> likes = new ArrayList<>();


    public Post(String content, User user, LocalDateTime createdAt) {
        this.content = content;
        this.user = user;
        this.createdAt = createdAt;
    }
    // Builds the photo URL using the user's ID and image filename.
    // Returns null if either is missing. @Transient keeps the URL out of the database.
    @Transient
    public String getImagePath() {
        return image;
    }

    // One post to many comments, mapped to post
    @OneToMany(mappedBy = "post")
    // Newest comes first
    @OrderBy("createdAt DESC")
    //Skipped so post > comment > post > comment doesn't loop forever
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    // Empty list, prevents null if there's no comments
    private List<Comment> comments = new ArrayList<>();

//    public void removeLike(Like like) {
//        this.likes.remove(like);
//    }

    public void toggleLike(User user) {
        Optional<Like> existingLike = likes.stream()
                .filter(like -> like.getUser().equals(user))
                .findFirst();

        if (existingLike.isPresent()) {
            likes.remove(existingLike.get());
        } else {
            likes.add(new Like(user, this));
        }
    }
    public int getLikeCount() {
        return likes != null ? likes.size() : 0;
    }

    public int getCommentCount() {
        return comments != null ? comments.size() : 0;
    }

    public List<User> likedByUsers() {
        List<User> usersWhoLiked = new ArrayList<>();
        if (likes == null) {
            return usersWhoLiked;
        }
        for (Like like : likes) {
            if (like != null && like.getUser() != null) {
                usersWhoLiked.add(like.getUser());
            }
        }
        return usersWhoLiked;
    }
}
