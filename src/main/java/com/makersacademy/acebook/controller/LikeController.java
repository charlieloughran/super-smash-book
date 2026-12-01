package com.makersacademy.acebook.controller;

import com.makersacademy.acebook.model.Like;
import com.makersacademy.acebook.model.Post;
import com.makersacademy.acebook.model.User;
import com.makersacademy.acebook.repository.LikeRepository;
import com.makersacademy.acebook.repository.PostRepository;
import com.makersacademy.acebook.repository.UserRepository;
import jakarta.transaction.Transactional;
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

    private final LikeRepository likeRepository;
    private final PostRepository postRepository;
    private final UserRepository userRepository;


    public LikeController(LikeRepository likeRepository, PostRepository postRepository, UserRepository userRepository) {
        this.likeRepository = likeRepository;
        this.postRepository = postRepository;
        this.userRepository = userRepository;
    }

    @PostMapping("/{postsId}/like")
    @Transactional
    public RedirectView likePost(@PathVariable Long postId, Principal principal) {
        User user = userRepository.findUserByUsername(principal.getName()).orElseThrow(() -> new RuntimeException("No User"));
        Post post = postRepository.findById(postId).orElseThrow(() -> new RuntimeException("No posts"));

        Optional<Like> currentlikes = likeRepository.findByPostAndUser(post, user);

        if (currentlikes.isPresent()) {
            likeRepository.delete(currentlikes.get());
        } else {
            likeRepository.save(new Like(user, post));

        }
        return new RedirectView("/posts");
    }
}

