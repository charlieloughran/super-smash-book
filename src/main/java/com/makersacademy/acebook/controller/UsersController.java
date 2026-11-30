package com.makersacademy.acebook.controller;

import com.makersacademy.acebook.model.User;
import com.makersacademy.acebook.repository.UserRepository;
import com.makersacademy.acebook.service.CurrentUserService;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.view.RedirectView;

import java.sql.SQLOutput;

@RestController
public class UsersController {


    @Autowired
    UserRepository userRepository;

    @Autowired
    CurrentUserService currentUserService;

    @GetMapping("/users/after-login")
    public RedirectView afterLogin() {
        //System.out.println("after login was called");
        currentUserService.getOrCreateCurrentUser();
        System.out.println(currentUserService.getCurrentUser());
        return new RedirectView("/posts");
    }
}
