package com.makersacademy.acebook.feature;


import com.makersacademy.acebook.model.Like;
import com.makersacademy.acebook.model.Post;
import com.makersacademy.acebook.model.User;
import com.makersacademy.acebook.repository.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

@ActiveProfiles("test")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class NotificationsTest {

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


    public void userIsNotifiedOfLike(){

        User userOfPost = new User("user1");
        userRepository.save(userOfPost);

        User userOfLike = new User("user2");
        userRepository.save(userOfLike);

        Post post = null; // was kicking off so initaliesed this so it would stop prompting me
        Optional<Like> savedLike = likeRepository.findByPostAndUser(post, userOfLike);
        assertThat(savedLike).isPresent();

    }
}
