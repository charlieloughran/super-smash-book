package com.makersacademy.acebook.feature;


import com.makersacademy.acebook.model.*;
import com.makersacademy.acebook.repository.*;
import com.makersacademy.acebook.service.FriendshipService;
import com.makersacademy.acebook.service.NotificationService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.in;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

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

    @Autowired
    PostRepository postRepository;

    @Autowired
    NotificationService notificationService;

    @Autowired
    FriendshipService friendshipService;


    private User recipient;
    private User interactor;

    private Post post;


    @BeforeEach
    public void setUp() {

        recipient = new User();
        recipient.setUsername("charlie");
        userRepository.save(recipient);

        interactor = new User();
        interactor.setUsername("danesh");
        userRepository.save(interactor);

        post = new Post("Post Content", recipient, LocalDateTime.of(2026, 12, 2, 14, 30));
        postRepository.save(post);

    }

    @AfterEach
    public void tearDown() {

        notificationRepository.deleteAll();
        userRepository.deleteAll();
    }



    // User is notified when another user likes their post for the first time

    @Test
    public void UserIsNotifiedOfLikeForFirstTime() {
        Like like = new Like(interactor, post);
        likeRepository.save(like);

        notificationService.createLikeNotification(recipient, interactor,  post, like);

        Optional<Notification> notification = notificationRepository.findByLikeId(like.getId());

        assertThat(notification).isPresent();
    }


    @Test //test that notification is created
    public void friendshipNotificationisCreated() {
        Friendship friendship = new Friendship(interactor,recipient);
        friendshipRepository.save(friendship);
        notificationService.createRequestNotification(recipient,interactor,friendship);

        Optional<Notification> notification = notificationRepository.findByFriendshipId(friendship.getId());
        assertThat(notification).isPresent();
    }
    @Test // test to make sure we don't get doubles
    public void duplicateFriendshipNotificationIsNotCreated(){
        Friendship friendship = new Friendship(interactor,recipient);
        friendshipRepository.save(friendship);
        notificationService.createRequestNotification(recipient,interactor,friendship);
        notificationService.createRequestNotification(recipient,interactor,friendship);

        List<Notification> notifications = notificationRepository.findAllByFriendshipId(friendship.getId());
        assertEquals(1,notifications.size());
    }

    @Test // test to see if the notification is populating the fields that is should and they are not left null
    public void friendshipNotificationHasExpectedFieldsAndUnreadState(){
        Friendship friendship = new Friendship(interactor, recipient);
        friendshipRepository.save(friendship);
        notificationService.createRequestNotification(recipient,interactor,friendship);
        Optional<Notification> notification = notificationRepository.findByFriendshipId(friendship.getId());
        assertThat(notification).isPresent();
        //assign the .get() on notification to notif to grab it from the optional above
        Notification notif = notification.get();

        assertNotNull(notif.getRecipient());
        assertNotNull(notif.getInteractor());
        assertNotNull(notif.getNotificationType());
        assertNotNull(notif.getFriendship());
        assertNotNull(notif.getCreatedAt());

    }

    @Test // test to see if an Accepted notification is created
    public void AcceptedNotificationIsCreated(){
        Friendship friendship = new Friendship(interactor,recipient);
        friendshipRepository.save(friendship);
        notificationService.createAcceptedNotification(recipient,interactor,friendship);
        Optional<Notification> notification = notificationRepository.findByFriendshipAndNotificationType(friendship,"accept");
        assertThat(notification).isPresent();
    }

    @Test // test to make sure accepted notifications are not doubled
    public void duplicateAcceptedNotificationsAreNotDuplicated(){
        Friendship friendship = new Friendship(interactor,recipient);
        friendshipRepository.save(friendship);
        notificationService.createAcceptedNotification(recipient,interactor,friendship);
        notificationService.createAcceptedNotification(recipient,interactor,friendship);

        List<Notification> notifications = notificationRepository.findAllByFriendshipAndNotificationType(friendship,"accept");
        assertEquals(1,notifications.size());
    }

    @Test // test to see if the notification is populating the fields that is should and they are not left null
    public void acceptedNotificationHasExpectedFieldsAndNotNull(){
        Friendship friendship = new Friendship(interactor, recipient);
        friendshipRepository.save(friendship);
        notificationService.createAcceptedNotification(recipient,interactor,friendship);
        Optional<Notification> notification = notificationRepository.findByFriendshipAndNotificationType(friendship,"accept");
        assertThat(notification).isPresent();
        //assign the .get() on notification to notif to grab it from the optional above
        Notification notif = notification.get();

        assertNotNull(notif.getRecipient());
        assertNotNull(notif.getInteractor());
        assertNotNull(notif.getNotificationType());
        assertNotNull(notif.getFriendship());
        assertNotNull(notif.getCreatedAt());

    }

    // Generated notification contains type 'like', the target postId, and the actorId of the user who liked it

    // User receives separate 'like' notifications when different users like the same post

    // User can receive 'like' notifications across multiple different posts they authored

    // User does not get notified when they like their own post

    // User is not notified when someone unlikes their post

    // User receives at most one active 'like' notification from the same user on a post while the like remains active

    // User is notified again when someone re-likes their post after unliking it (provided the cooldown has passed and the previous notification wasn't read)

    // User is not notified if someone toggles their like on a post within 10 minutes of the previous toggle

    // User is notified again if someone re-likes their post after the 10-minute cooldown window has elapsed

    // User is not notified again for a re-like if they have already read the previous 'like' notification for that post

    // User cannot see duplicate identical notification records in their notification feed list

    // Unauthenticated requests cannot trigger a like action or generate a notification

}
