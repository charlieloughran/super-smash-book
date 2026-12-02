package com.makersacademy.acebook.controller;

import com.makersacademy.acebook.model.Post;
import com.makersacademy.acebook.model.User;
import com.makersacademy.acebook.repository.LikeRepository;
import com.makersacademy.acebook.repository.PostRepository;
import com.makersacademy.acebook.repository.UserRepository;
import com.makersacademy.acebook.service.CurrentUserService;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.HashMap;
import java.util.List;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.servlet.view.RedirectView;

import java.sql.SQLOutput;
import java.util.Map;

@RestController
public class UsersController {


    @Autowired
    UserRepository userRepository;

    @Autowired
    CurrentUserService currentUserService;
    @Autowired
    private PostRepository postRepository;

    @GetMapping("/users/after-login")
    public RedirectView afterLogin() {
        //System.out.println("after login was called");
        currentUserService.getOrCreateCurrentUser();
        System.out.println(currentUserService.getCurrentUser());
        return new RedirectView("/users/profile");
    }

    @GetMapping("/users/profile") // Show the User their profile
    public ModelAndView showUserProfile() {
        User currentUser = currentUserService.getCurrentUser();
        List<Post> posts = postRepository.findByUserOrderByCreatedAtDesc(currentUser);

        ModelAndView myPage = new ModelAndView("/users/profile");
        myPage.addObject("user", currentUser);
        myPage.addObject("posts", posts);
        return myPage;
    }

    // Runs when bio form on profile is submitted
    @PostMapping("/users/profile/bio")
    public RedirectView updateBio(@RequestParam String bio, RedirectAttributes redirectAttributes){
        String trimmedBio = bio.trim();
        //rejects if bio is too long
        if (trimmedBio.length() > 300){
            redirectAttributes.addFlashAttribute("bioError", "Bio can't be longer than 300 characters.");
            return new RedirectView("/users/profile");
        }

        //Saves bio, empty box deletes
        User currentUser = currentUserService.getCurrentUser();
        currentUser.setBio(trimmedBio.isEmpty() ? null : trimmedBio);
        userRepository.save(currentUser);
        return new RedirectView(("/users/profile"));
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
