package com.makersacademy.acebook.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;


@Data
@Entity
@Table(name="FRIENDSHIPS")
@NoArgsConstructor
@Getter
@Setter
public class Friendships {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // fetch type lazy means that it won't load the related user from the database until code accesses that field
    @ManyToOne(fetch = FetchType.LAZY)
    //Join the user database on id, for the requester
    @JoinColumn(name = "requester_id",referencedColumnName = "id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    //Join the user database on id for the addressee
    @JoinColumn(name = "addressee_id",referencedColumnName = "id",nullable = false)
    private User friend;

    @Column(nullable = false)
    private boolean accepted = false;

    //CreationTimestamp populates the createdAt with the time it was created!
    @CreationTimestamp
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;



}
