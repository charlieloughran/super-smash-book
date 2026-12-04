package com.makersacademy.acebook.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.servlet.ModelAndView;

@Controller
public class NotificationsController {

    @GetMapping("/notifications") // Show friends profile
    public ModelAndView showNotifications() {
        return new ModelAndView("/notifications/index");
    }

}
