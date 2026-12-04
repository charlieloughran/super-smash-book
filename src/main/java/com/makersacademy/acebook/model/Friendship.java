package com.makersacademy.acebook.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;


@Data
@Entity
@Table(name="FRIENDSHIPS")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class Friendship {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ToString.Exclude
    @ManyToOne
    //Join the user database on id, for the requester
    @JoinColumn(name = "requester_id",referencedColumnName = "id", nullable = false)
    private User user;

    @ToString.Exclude
    @ManyToOne
    //Join the user database on id for the addressee
    @JoinColumn(name = "addressee_id",referencedColumnName = "id",nullable = false)
    private User friend;

    @Column(nullable = false)
    private boolean accepted = false;

    //CreationTimestamp populates the createdAt with the time it was created!
    @CreationTimestamp
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    public Friendship(User user, User friend){
        this.user = user;
        this.friend = friend;
    }

}
