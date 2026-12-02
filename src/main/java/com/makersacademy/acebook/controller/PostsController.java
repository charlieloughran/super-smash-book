package com.makersacademy.acebook.controller;

import com.makersacademy.acebook.model.Like;
import com.makersacademy.acebook.model.Post;
import com.makersacademy.acebook.model.User;
import com.makersacademy.acebook.repository.LikeRepository;
import com.makersacademy.acebook.repository.PostRepository;
import com.makersacademy.acebook.service.CurrentUserService;
import net.minidev.json.JSONUtil;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.view.RedirectView;

import java.util.List;


@Controller
public class PostsController {

    @Autowired
    PostRepository postRepository;

    @Autowired
    CurrentUserService currentUserService;

    @Autowired
    LikeRepository likeRepository;


    @GetMapping("/posts")
    public String index(Model model) {
        List<Post> posts = postRepository.findAllByOrderByCreatedAtDesc();

        for (Post post : posts){
            List<Like> likesPerPost = likeRepository.findAllByPostId(post.getId());
            post.setLikes(likesPerPost);

        }
        model.addAttribute("posts", posts);
        model.addAttribute("post", new Post());
//        added the logged in users username, needed to make it clickable
        model.addAttribute("currentUsername", currentUserService.getCurrentUsername());

        return "posts/index";
    }

    @PostMapping("/posts")
    public RedirectView create(@ModelAttribute Post post) {
        User loggedInUser = currentUserService.getCurrentUser();

        post.setUser(loggedInUser);
        postRepository.save(post);
        return new RedirectView("/posts");
    }

    @GetMapping("/posts/add") // Add a new post on its own page
    public ModelAndView createPost () {
        ModelAndView newPost = new ModelAndView("/posts/new");
        Iterable<Post> posts = postRepository.findAll();
        newPost.addObject("posts", posts);
        newPost.addObject("post", new Post());
        return newPost;
    }

    @GetMapping("/posts/show") // Shows post details Likes and Comments
    public ModelAndView showPostDetails () {
        return new ModelAndView("/posts/show");
    }


}
