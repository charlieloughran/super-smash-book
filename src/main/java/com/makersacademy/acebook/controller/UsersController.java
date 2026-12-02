package com.makersacademy.acebook.controller;

import com.makersacademy.acebook.model.User;
import com.makersacademy.acebook.model.Post;
import com.makersacademy.acebook.repository.PostRepository;
import com.makersacademy.acebook.repository.UserRepository;
import com.makersacademy.acebook.service.CurrentUserService;
import org.springframework.beans.factory.annotation.Autowired;
import java.util.List;
import java.util.Optional;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.view.RedirectView;

import java.sql.SQLOutput;

@RestController
public class UsersController {


    @Autowired
    UserRepository userRepository;

    @Autowired
    CurrentUserService currentUserService;

    @Autowired
    PostRepository postRepository;

    @GetMapping("/users/after-login")
    public RedirectView afterLogin() {
        //System.out.println("after login was called");
        currentUserService.getOrCreateCurrentUser();
        System.out.println(currentUserService.getCurrentUser());
        return new RedirectView("/users/profile");
    }

    @GetMapping("/users/{id}")
    public ModelAndView showUserById(@PathVariable Long id) {
        Optional<User> userOptional = userRepository.findById(id);

        if (userOptional.isEmpty()) {
            ModelAndView notFoundView = new ModelAndView("users/not-found");
            notFoundView.setStatus(HttpStatus.NOT_FOUND);
            return notFoundView;
        }

        User profileUser = userOptional.get();
        User currentUser = currentUserService.getOrCreateCurrentUser();
        boolean isOwnProfile = currentUser.getId().equals(profileUser.getId());
        List<Post> posts = postRepository.findByUserOrderByCreatedAtDesc(profileUser);

        ModelAndView modelAndView = new ModelAndView("users/show");
        modelAndView.addObject("profileUser", profileUser);
        modelAndView.addObject("isOwnProfile", isOwnProfile);
        modelAndView.addObject("areFriends", false);
        modelAndView.addObject("posts", posts);
        return modelAndView;
    }

    @GetMapping("/users/profile") // Show the User their profile
    public ModelAndView showUserProfile() {
        return new ModelAndView("/users/profile");
    }

    @GetMapping("/users/show") // Show friends profile
    public ModelAndView showFriendProfile() {
        return new ModelAndView("/users/show");
    }

    @GetMapping("/users/posts") // Show users posts
    public ModelAndView showUserPosts() {
        return new ModelAndView("/users/posts");
    }

    @GetMapping("/users/posts/photos") // Show users posts
    public ModelAndView showUserPostPhotos() {
        return new ModelAndView("/users/photos");
    }

    @GetMapping("/users/search")
    public ModelAndView searchUsers(@RequestParam(name = "query", defaultValue = "") String query) {
        List<User> users = userRepository.findByNameContainingIgnoreCaseOrUsernameContainingIgnoreCase(query, query);

        ModelAndView modelAndView = new ModelAndView("users/search");
        modelAndView.addObject("query", query);
        modelAndView.addObject("users", users);
        return modelAndView;
    }
}