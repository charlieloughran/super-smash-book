package com.makersacademy.acebook.controller;

import com.makersacademy.acebook.model.Post;
import com.makersacademy.acebook.service.FriendshipService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.servlet.ModelAndView;

@Controller
public class FriendsController {

    @Autowired
    FriendshipService friendshipService;
    @Autowired

    @GetMapping("/friends") // Shows post details Likes and Comments
    public ModelAndView showFriendsList () {
        return new ModelAndView("/friends/index");
    }

    @GetMapping("/friends/requests") // Shows post details Likes and Comments
    public ModelAndView showFriendRequests () {
        return new ModelAndView("/friends/requests");
    }
}


