package com.makersacademy.acebook.controller;

import com.makersacademy.acebook.model.Notification;
import com.makersacademy.acebook.repository.NotificationRepository;
import com.makersacademy.acebook.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.servlet.ModelAndView;

import java.util.Iterator;
import java.util.List;

@Controller
public class NotificationsController {


    @Autowired
    NotificationService notificationService;

    @Autowired
    NotificationRepository notificationRepository;

    @Autowired


    @GetMapping("/notifications") // Show friends profile
    public ModelAndView showNotifications() {
        ModelAndView notificationsPage = new ModelAndView("/notifications/index");

        Iterable<Notification> notifications = notificationRepository.findAll();

        notificationsPage.addObject("notifications", notifications);

        return notificationsPage;
    }
}
