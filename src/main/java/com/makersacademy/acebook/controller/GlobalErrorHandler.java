package com.makersacademy.acebook.controller;


import com.makersacademy.acebook.model.User;
import com.makersacademy.acebook.repository.UserRepository;
import com.makersacademy.acebook.service.CurrentUserService;
import com.makersacademy.acebook.service.NotificationService;

import org.springframework.security.core.Authentication;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.servlet.ModelAndView;

import java.util.Optional;


@ControllerAdvice
public class GlobalErrorHandler {

    @Autowired
    NotificationService notificationService;
    @Autowired
    CurrentUserService currentUserService;
    @Autowired
    UserRepository userRepository;


    @ExceptionHandler(IllegalStateException.class)
    public ModelAndView handleIllegalStateException(
            IllegalStateException exception) {

        ModelAndView modelAndView = new ModelAndView("/error");

        modelAndView.addObject("errorMessage", exception.getMessage());

        return modelAndView;
    }


    @ModelAttribute("unreadCount")

    public int unreadCount(Authentication authentication){
        if (authentication == null){
            return 0;
        }
        Optional<User> userOptional = userRepository.findUserByUsername(currentUserService.getCurrentUsername());
        if (userOptional.isEmpty()){
            return 0;
        }
        return notificationService.allUnreadNotifications(currentUserService.getCurrentUser());
    }

    @ModelAttribute("navUser")
    public User navUser(Authentication authentication){
        if(authentication == null){
            return null;
        }
        Optional<User> userOptional = userRepository.findUserByUsername(currentUserService.getCurrentUsername());
        if (userOptional.isEmpty()){
            return null;
        }
        return userOptional.get();
        }
    }
