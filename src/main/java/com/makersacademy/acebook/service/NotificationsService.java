package com.makersacademy.acebook.service;

import com.makersacademy.acebook.model.*;
import com.makersacademy.acebook.repository.*;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.expression.spel.ast.NullLiteral;
import org.springframework.stereotype.Service;

@Service
public class NotificationsService {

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



    public Notification createLikeNotification(User recipient, User interactor, Post post, Like like){

        Notification notification = new Notification(recipient, interactor, "like", post, null, null, null );
        notificationRepository.save(notification);
        return notification;

    }


@Transactional
public void createRequestNotification(User receiver, User sender, Friendship friendship){

    Notification exists = notificationRepository.findbyRecieverandSender(receiver, sender);

    Notification notification = new Notification(receiver,sender,"request",null,null,null,friendship);
    notificationRepository.save(notification);

}

@Transactional
    public void createAcceptedNotification(User Accepter, User Sender, Friendship friendship) {
    //Notification exists = notificationRepository.findbyfriedn() - needs work

    Notification notification = new Notification(Sender, Accepter,"accept",null,null,null,friendship);
    notificationRepository.save(notification);

}







}
