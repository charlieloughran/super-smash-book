package com.makersacademy.acebook.controller;

import com.makersacademy.acebook.model.Notification;
import com.makersacademy.acebook.model.User;
import com.makersacademy.acebook.service.CurrentUserService;
import com.makersacademy.acebook.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.view.RedirectView;

@Controller
public class PlayController {

    @Autowired
    NotificationService notificationService;

    @Autowired
    CurrentUserService currentUserService;


    @GetMapping("/play")
    public ModelAndView play() {

        return new ModelAndView("/play/index");
    }

    // Challenge a player to a brawl
    @PostMapping("/play/{friendId}/challenge")
    public RedirectView challengeFriend(@PathVariable Long friendId){

        User currentUser = currentUserService.getCurrentUser();

        notificationService.createPlayNotification(friendId, currentUser.getId());

        return new RedirectView("/play");

    }
}
