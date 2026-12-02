package com.makersacademy.acebook.model;

import jakarta.persistence.*;

import lombok.*;

import java.util.ArrayList;
import java.util.List;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Data
@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(name = "POSTS")
public class Post {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String content;

    @CreationTimestamp
    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @ManyToOne
    @JoinColumn(name = "user_id")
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

    // One post to many comments, mapped to post
    @OneToMany(mappedBy = "post")
    // Newest comes first
    @OrderBy("createdAt DESC")
    //Skipped so post > comment > post > comment doesn't loop forever
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    // Empty list, prevents null if there's no comments
    private List<Comment> comments = new ArrayList<>();

    public int getLikeCount() {
        return likes != null ? likes.size() : 0;
    }

    public void addLike(Like like){
        this.likes.add(like);
    }

    public int getCommentCount() {
        return comments != null ? comments.size() : 0;
    }
}
