package com.makersacademy.acebook.service;

import com.makersacademy.acebook.model.*;
import com.makersacademy.acebook.repository.*;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Optional;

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


    @Transactional
    public void createLikeNotification(User recipient, User interactor, Post post, Like like) {

//        only notify if interactor and recipient are different users AND post contains this like AND notification does not exist for this interaction already
        if (!Objects.equals(recipient.getId(), interactor.getId()) && (!notificationRepository.existsByRecipientAndInteractorAndPostAndNotificationType(recipient, interactor, post, "like"))) {
            Notification notification = new Notification(recipient, interactor, "like", post, null, like, null);
            notificationRepository.save(notification);
        }

    }

    @Transactional
    public void createCommentNotification(User recipient, User interactor, Post post, Comment comment) {

//        only notify if interactor and recipient are different users AND post contains this comment AND notification does not exist for this interaction already
        if (!Objects.equals(recipient.getId(), interactor.getId()) && (!notificationRepository.existsByRecipientAndInteractorAndPostAndNotificationType(recipient, interactor, post, "comment"))) {
            Notification notification = new Notification(recipient, interactor, "comment", post, comment, null, null);
            notificationRepository.save(notification);
        }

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
    @Transactional
    public void createChatNotification(User recipient, User sender) {

        if(Objects.equals(recipient.getId(), sender.getId())){
            return;
        }
        boolean exists = notificationRepository.existsByRecipientAndInteractorAndNotificationTypeAndReadFalse(recipient, sender, "message");
        if (exists) {
            return;
        }

        Notification notification = new Notification(
                recipient,
                sender,
                "message",
                null,
                null,
                null,
                null
        );
        notificationRepository.save(notification);
    }

    @Transactional
    public void createPlayNotification(Long recipientId, Long interactorId) {

        User recipient = userRepository.findById(recipientId)
                .orElseThrow(() -> new EntityNotFoundException("Recipient not found: " + recipientId));

        User interactor = userRepository.findById(interactorId)
                .orElseThrow(() -> new EntityNotFoundException("Interactor not found: " + interactorId));

        boolean areFriends = friendshipRepository
                .existsByAcceptedTrueAndUser_IdAndFriend_IdOrAcceptedTrueAndUser_IdAndFriend_Id(
                        recipient.getId(), interactor.getId(), interactor.getId(), recipient.getId());

        // If users are friends, create a notification that asks the other user to play
        if (areFriends){
            Notification notification = new Notification(recipient, interactor, "challenge", null, null, null, null);
            notificationRepository.save(notification);
        }



    }

    @Transactional
    public Notification markAsRead(Long notificationId, User currentUser){
        Notification notification = notificationRepository.findByIdAndRecipientId(notificationId, currentUser.getId());

        if (notification != null) {
            notification.setRead(true);
        }
        return notification;
    }


    @Transactional
    public void markAllAsRead(User currentUser){
        for (Notification notification : notificationRepository.findAllByRecipientIdAndReadFalse(currentUser.getId())){
            notification.setRead(true);
        }
    }


    @Transactional
    public int allUnreadNotifications(User currentUser) {
        int count = 0;
        for (Notification notification : notificationRepository.findAllByRecipientIdAndReadFalse(currentUser.getId())) {
            count +=1;
        }

        return count;
    }
}
