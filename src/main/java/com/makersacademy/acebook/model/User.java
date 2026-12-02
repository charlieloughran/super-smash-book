package com.makersacademy.acebook.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

import java.util.ArrayList;

import static java.lang.Boolean.TRUE;

@Data
@Entity
@NoArgsConstructor
@Table(name = "USERS")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String username;
    private boolean enabled;
    private String name;
    private String bio;

    @ToString.Exclude
    @OneToMany(mappedBy = "user")
    // Added this to avoid infinite loop when printing a user as text
    @ToString.Exclude
    // Same as above
    @EqualsAndHashCode.Exclude
    private List<Post> posts = new ArrayList<>();


    public User(String username) {
        this.username = username;
    }

}
