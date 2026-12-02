package com.makersacademy.acebook.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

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

    @OneToMany(mappedBy = "user")
    private List<Post> posts = new ArrayList<>();


    public User(String username, boolean enabled, String name) {
        this.username = username;
        this.enabled = TRUE;
        this.name = name;
    }

}
