package com.makersacademy.acebook.controller;

import com.makersacademy.acebook.model.Like;
import com.makersacademy.acebook.model.Post;
import com.makersacademy.acebook.model.User;
import com.makersacademy.acebook.repository.LikeRepository;
import com.makersacademy.acebook.repository.PostRepository;
import com.makersacademy.acebook.repository.UserRepository;
import com.makersacademy.acebook.service.CurrentUserService;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.view.RedirectView;

import java.security.Principal;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/posts")
public class LikeController {

    @Autowired
    LikeRepository likeRepository;

    @Autowired
    PostRepository postRepository;

    @Autowired
    UserRepository userRepository;


    @Autowired
    CurrentUserService currentUserService;

    @PostMapping("/{postId}/like")
    @Transactional
    public RedirectView likePost(@PathVariable Long postId, Principal principal) {
//        User user = userRepository.findUserByUsername(principal.getName()).orElseThrow(() -> new RuntimeException("No User"));
        User currentUser = currentUserService.getCurrentUser();
        Post post = postRepository.findById(postId).orElseThrow(() -> new RuntimeException("No posts"));

        Optional<Like> currentlikes = likeRepository.findByPostAndUser(post, currentUser);
        System.out.println("Havent reached it yet");
        System.out.println(currentlikes);
        if (currentlikes.isPresent()) {
            likeRepository.delete(currentlikes.get());
        } else {
            likeRepository.save(new Like(currentUser, post));

        }

        return new RedirectView("/posts");
    }
}

