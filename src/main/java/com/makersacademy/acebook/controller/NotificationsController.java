package com.makersacademy.acebook.controller;

import com.makersacademy.acebook.model.Notification;
import com.makersacademy.acebook.model.User;
import com.makersacademy.acebook.repository.NotificationRepository;
import com.makersacademy.acebook.service.CurrentUserService;
import com.makersacademy.acebook.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.view.RedirectView;

import java.util.List;


@Controller
public class NotificationsController {


    @Autowired
    NotificationService notificationService;

    @Autowired
    NotificationRepository notificationRepository;

    @Autowired
    CurrentUserService currentUserService;


    @GetMapping("/notifications")
    public ModelAndView showNotifications() {
        ModelAndView notificationsPage = new ModelAndView("/notifications/index");

        User loggedInUser = currentUserService.getCurrentUser();


        List<Notification> notifications = notificationRepository.findAllByRecipientIdAndReadFalseOrderByCreatedAtDesc(loggedInUser.getId());

        notificationsPage.addObject("notifications", notifications);

        return notificationsPage;
    }

    @GetMapping("/notifications/{id}/go")
    public RedirectView openNotification(@PathVariable Long id) {
        Notification notification = notificationService.markAsRead(id,currentUserService.getCurrentUser());
        if (notification == null){
            return new RedirectView("/notifications");
        }

        if ("like".equals(notification.getNotificationType()) && notification.getPost() != null) {
            return new RedirectView("/posts#post-" + notification.getPost().getId());
        }

        if ("comment".equals(notification.getNotificationType()) && notification.getPost() != null) {
            return new RedirectView("/posts#post-" + notification.getPost().getId());
        }
        if ("message".equals(notification.getNotificationType())) {
            return new RedirectView("/messages/" + notification.getInteractor().getId());
        }
        if ("request".equals(notification.getNotificationType())){
            return new RedirectView("/friends/requests");
        }

        if ("accept".equals(notification.getNotificationType())) {
            return new RedirectView("/users/" + notification.getInteractor().getId());
        }
        if ("challenge".equals(notification.getNotificationType())) {
            return new RedirectView("/play");
        }

        return new RedirectView("/notifications");
    }

    @PostMapping("/notifications/read-all")
    public RedirectView markAllAsRead() {
        notificationService.markAllAsRead(currentUserService.getCurrentUser());
        return new RedirectView("/notifications");
    }

}

