package com.makersacademy.acebook.service;

import com.makersacademy.acebook.model.Friendship;
import com.makersacademy.acebook.model.Notification;
import com.makersacademy.acebook.model.Post;
import com.makersacademy.acebook.model.User;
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
