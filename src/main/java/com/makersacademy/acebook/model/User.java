package com.makersacademy.acebook.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.util.List;

import java.util.ArrayList;

import static java.lang.Boolean.TRUE;

@Data
@Entity

@Table(name = "USERS")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String username;
    private boolean enabled;
    @Column(name = "image_url", nullable = true, length = 255)
    private String image_url;
    private String name;
    private String bio;

    @OneToMany(mappedBy = "user")
    // Added this to avoid infinite loop when printing a user as text
    @ToString.Exclude
    // Same as above
    @EqualsAndHashCode.Exclude
    private List<Post> posts = new ArrayList<>();

    @OneToMany(mappedBy ="user")
    private List<Friendship> sentRequests = new ArrayList<>();

    @OneToMany(mappedBy ="friend")
    private List<Friendship> receivedRequests = new ArrayList<>();



    public User() {
        this.enabled = TRUE;
    }

    public User(String username) {
        this.username = username;
        this.enabled = TRUE;
    }


}
