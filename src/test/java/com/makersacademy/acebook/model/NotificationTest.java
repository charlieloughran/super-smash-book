package com.makersacademy.acebook.model;

import static org.assertj.core.api.Assertions.assertThat;

import com.makersacademy.acebook.repository.NotificationRepository;
import com.makersacademy.acebook.repository.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@ActiveProfiles("test")
@SpringBootTest
public class NotificationTest {


    @Autowired
    UserRepository userRepository;

    @Autowired
    NotificationRepository notificationRepository; // Assumes you have a NotificationRepository interface

    private User recipient;
    private User interactor;

    @BeforeEach
    public void setUp() {

        recipient = new User();
        recipient.setUsername("charlie");
        userRepository.save(recipient);

        interactor = new User();
        interactor.setUsername("danesh");
        userRepository.save(interactor);
    }

    @AfterEach
    public void tearDown() {

        notificationRepository.deleteAll();
        userRepository.deleteAll();
    }


    @Test
    public void testNotificationConstructs() {

        Notification notification = new Notification();
        notification.setRecipient(recipient);
        notification.setInteractor(interactor);
        notification.setNotificationType("LIKE");
        notification.setRead(false);

        Notification savedNotification = notificationRepository.save(notification);

        assertThat(savedNotification.getId()).isNotNull();
        assertThat(savedNotification.getRecipient().getUsername()).isEqualTo("charlie");
        assertThat(savedNotification.getInteractor().getUsername()).isEqualTo("danesh");
        assertThat(savedNotification.getNotificationType()).isEqualTo("LIKE");
        assertThat(savedNotification.isRead()).isFalse();
        assertThat(savedNotification.getCreatedAt()).isNotNull();
    }
}