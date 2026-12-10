package com.makersacademy.acebook.controller;

import com.makersacademy.acebook.model.User;

import com.makersacademy.acebook.service.CurrentUserService;
import com.makersacademy.acebook.service.LikeService;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.view.RedirectView;


@RestController
@RequestMapping("/posts")
public class LikeController {

    @Autowired
    CurrentUserService currentUserService;

    @Autowired
    LikeService likeService;

    @PostMapping("/{postId}/like")
    @Transactional
    public RedirectView likePost(@PathVariable Long postId) {
        User currentUser = currentUserService.getCurrentUser();
        likeService.toggleLike(postId, currentUser);
        return new RedirectView("/posts#post-" + postId);
    }
}

