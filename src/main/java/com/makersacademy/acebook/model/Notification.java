package com.makersacademy.acebook.model;


import jakarta.persistence.*;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Data
@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(name = "notifications")
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "recipient_id", nullable = false)
    private User recipient;

    @ManyToOne
    @JoinColumn(name = "interactor_id", nullable = false)
    private User interactor;

    @Column(name = "type", nullable = false, length = 30)
    private String notificationType;

    @ManyToOne
    @JoinColumn(name = "post_id")
    private Post post;

    @ManyToOne
    @JoinColumn(name = "comment_id")
    private Comment comment;

    @ManyToOne
    @JoinColumn(name = "like_id")
    private Like like;

    @ManyToOne
    @JoinColumn(name = "friendships_id")
    private Friendship friendship;

    @Column(name = "is_read", nullable = false)
    private boolean isRead = false;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();



    public Notification (
            User recipient,
            User interactor,
            String notificationType,
            Post post,
            Comment comment,
            Like like,
            Friendship friendship

    ) {

        this.recipient = recipient;
        this.interactor = interactor;
        this.notificationType = notificationType;
        this.post = post;
        this.comment = comment;
        this.like = like;
        this.friendship = friendship;
        this.isRead = false;
        this.createdAt = LocalDateTime.now();
    }






}
