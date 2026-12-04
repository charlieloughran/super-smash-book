package com.makersacademy.acebook.feature;


import com.makersacademy.acebook.model.Like;
import com.makersacademy.acebook.model.User;
import com.makersacademy.acebook.repository.*;
import com.makersacademy.acebook.service.FriendshipService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import com.makersacademy.acebook.model.Notification;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

@ActiveProfiles("test")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class notificationsTest2 {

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

    @Autowired
    FriendshipService friendshipService;


    private User user1;
    private User user2;


    @BeforeEach
    public void setup() {
        user1 = new User("Jon");
        userRepository.save(user1);
        user2 = new User("Charlie");
        userRepository.save(user2);
    }


    @Test
    public void userIsNotifiedOfFriendshipRequest(){
         friendshipService.sendFriendRequest(user1.getId(),user2.getId());
         assertThat(notificationRepository.findbynotificationId(Long notificationId)).isPresent();
    }