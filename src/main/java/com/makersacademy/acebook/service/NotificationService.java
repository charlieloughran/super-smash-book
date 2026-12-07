package com.makersacademy.acebook.service;

import com.makersacademy.acebook.model.*;
import com.makersacademy.acebook.repository.*;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class NotificationService {

    @Autowired
    UserRepository userRepository;

    @Autowired
    LikeRepository likeRepository;

    @Autowired
    CommentRepository commentRepository;

    @Autowired
    FriendshipRepository friendshipRepository;

    @Autowired
    NotificationRepository notificationRepository;


    public void createLikeNotification(User recipient, User interactor, Post post, Like like){

        Notification notification = new Notification(recipient, interactor, "like", post, null, like, null );
        notificationRepository.save(notification);

    }

    @Transactional
    public void createRequestNotification(User receiver, User sender, Friendship friendship){

        boolean exists = notificationRepository.existsByFriendshipAndNotificationType(friendship, "request");
        if (exists){
            return;
        }
        Notification notification = new Notification(
                receiver,
                sender,
                "request",
                null,
                null,
                null,
                friendship
        );

        notificationRepository.save(notification);


    }

    @Transactional
    public void createAcceptedNotification(User Accepter, User Sender, Friendship friendship) {

        boolean exists = notificationRepository.existsByFriendshipAndNotificationType(friendship,"accept");
        if (exists){
            return;
        }

        Notification notification = new Notification(
                Sender,
                Accepter,
                "accept",
                null,
                null,
                null,
                friendship
        );
        notificationRepository.save(notification);

    }
}
