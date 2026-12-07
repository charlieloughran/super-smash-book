package com.makersacademy.acebook.model;

import jakarta.persistence.*;
import lombok.*;

import java.util.List;

import java.util.ArrayList;

import static java.lang.Boolean.TRUE;

@Data
@Entity
@Setter
@Getter
@Table(name = "USERS")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String username;
    private boolean enabled;

    private String name;
    private String bio;

    @Column(name = "image", nullable = true)
    private String image;

    @OneToMany(mappedBy = "user")
    // Added this to avoid infinite loop when printing a user as text
    @ToString.Exclude
    // Same as above
    @EqualsAndHashCode.Exclude
    private List<Post> posts = new ArrayList<>();

    @ToString.Exclude
    @OneToMany(mappedBy ="user")
    private List<Friendship> sentRequests = new ArrayList<>();

    @ToString.Exclude
    @OneToMany(mappedBy ="friend")
    private List<Friendship> receivedRequests = new ArrayList<>();



    public User() {
        this.enabled = TRUE;
    }

    public User(String username) {
        this.username = username;
        this.enabled = TRUE;
    }

    // saves the path to an object in memory but doesnt stroe it in the database
    @Transient
    public String getImagePath() {
        if (image == null ) return null;

        return "/profile-photos/" + id + "/" + image;
    }


}
