package com.makersacademy.acebook.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

//@Data for getters, setters etc
@Data
//@Entity to map it to DB table
@Entity
//@Table for the target table
@Table(name = "COMMENTS")
public class Comment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String content;

    // Hibernate sends NULL, bellow adds the datetime to the DB
    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;
    private boolean edited;

    //ManyToOne to account for comments linking to one post
    @ManyToOne
    //Map to post_id
    @JoinColumn(name = "post_id")
    //Prevents infinite loop, comment > post > comment > post... etc.
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Post post;

    @ManyToOne
    @JoinColumn(name = "user_id")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private User user;
}
