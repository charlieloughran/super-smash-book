package com.makersacademy.acebook.feature;


import com.makersacademy.acebook.model.*;
import com.makersacademy.acebook.repository.*;
import com.makersacademy.acebook.service.FriendshipService;
import com.makersacademy.acebook.service.LikeService;
import com.makersacademy.acebook.service.NotificationService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.in;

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

    @Autowired
    LikeService likeService;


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

        postRepository.deleteAll();
        likeRepository.deleteAll();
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


    @Test
    public void friendshipNotificationisCreated() {
        Friendship friendship = new Friendship(interactor,recipient);
        friendshipRepository.save(friendship);
        notificationService.createRequestNotification(recipient,interactor,friendship);

        Optional<Notification> notification = notificationRepository.findByFriendshipId(friendship.getId());
        assertThat(notification).isPresent();
    }

    // Generated notification contains type 'like', the target postId, and the actorId of the user who liked it

    @Test
    public void generatedNotificationIsOfTypeLike() {
        Like like = new Like(interactor, post);
        likeRepository.save(like);

        notificationService.createLikeNotification(recipient, interactor, post, like);

        Notification notification = notificationRepository.findByLikeId(like.getId())
                .orElseThrow(() -> new AssertionError("Expected notification for like id " + like.getId()));

        assertThat(notification.getNotificationType()).isEqualTo("like");

    }

    // User receives separate 'like' notifications when different users like the same post

    @Test
    public void userCanRecieveLikesFromMultipleUsersOnSinglePost() {

        User firstInteractor = new User("liker1");
        User secondInteractor = new User("liker2");
        userRepository.save(firstInteractor);
        userRepository.save(secondInteractor);

        Like firstLike = new Like(firstInteractor, post);
        Like secondLike = new Like(secondInteractor, post);
        likeRepository.save(firstLike);
        likeRepository.save(secondLike);

        notificationService.createLikeNotification(recipient, firstInteractor, post, firstLike);
        notificationService.createLikeNotification(recipient, secondInteractor, post, secondLike);

        Notification firstNotification = notificationRepository.findByLikeId(firstLike.getId())
                .orElseThrow(() -> new AssertionError("Expected notification for like id " + firstLike.getId()));
        Notification secondNotification = notificationRepository.findByLikeId(secondLike.getId())
                .orElseThrow(() -> new AssertionError("Expected notification for like id " + secondLike.getId()));

        assertThat(firstNotification.getId()).isNotEqualTo(secondNotification.getId());
        assertThat(firstNotification.getNotificationType()).isEqualTo("like");
        assertThat(secondNotification.getNotificationType()).isEqualTo("like");

    }


    // User can receive 'like' notifications across multiple different posts they authored

    @Test
    public void userCanReceiveLikeNotificationsFromSameUserAcrossMultiplePosts(){

        Post new_post = new Post("Some Content", recipient, LocalDateTime.of(2026,12,12,12,12));
        postRepository.save(new_post);

        Like firstLike = new Like(interactor, post);
        Like secondLike = new Like(interactor, new_post);
        likeRepository.save(firstLike);
        likeRepository.save(secondLike);

        notificationService.createLikeNotification(recipient, interactor, post, firstLike);
        notificationService.createLikeNotification(recipient, interactor, new_post, secondLike);

        Notification firstNotification = notificationRepository.findByLikeId(firstLike.getId())
                .orElseThrow(() -> new AssertionError("Expected notification for like id " + firstLike.getId()));
        Notification secondNotification = notificationRepository.findByLikeId(secondLike.getId())
                .orElseThrow(() -> new AssertionError("Expected notification for like id " + secondLike.getId()));


        assertThat(firstNotification.getPost().getId()).isEqualTo(post.getId());
        assertThat(secondNotification.getPost().getId()).isEqualTo(new_post.getId());

        assertThat(firstNotification.getId()).isNotEqualTo(secondNotification.getId());
        assertThat(firstNotification.getInteractor().getId()).isEqualTo(secondNotification.getInteractor().getId());


    }


    // User does not get notified when they like their own post

    @Test
    public void userDoesNotGetNotifiedWhenLikeTheirOwnPost(){

        Like like = new Like(recipient, post);
        likeRepository.save(like);

        notificationService.createLikeNotification(recipient, recipient, post, like);

        assertThat(notificationRepository.findByLikeId(like.getId())).isEmpty();

    }



    // User is not notified when someone unlikes their post

    @Test
    public void userIsNotNotifiedWhenSomeoneUnlikesTheirPost() {
        Like like = new Like(recipient, post);
        likeRepository.save(like);

        likeRepository.delete(like);

        notificationService.createLikeNotification(recipient, recipient, post, like);

        assertThat(notificationRepository.findByLikeId(like.getId())).isEmpty();

    }

    // User receives at most one active 'like' notification from the same user on a post while the like remains active

    @Test
    public void userReceivesOneActiveLikeNotificationFromTheSameUserWhileLikeExists() {
        Like like = new Like(interactor, post);
        likeRepository.save(like);

        notificationService.createLikeNotification(recipient, interactor, post, like);
        notificationService.createLikeNotification(recipient, interactor, post, like);

        assertThat(notificationRepository.findByLikeId(like.getId())).isPresent();
        assertThat(notificationRepository.countByRecipientAndInteractorAndPostAndNotificationType(recipient, interactor, post, "like")).isEqualTo(1);

    }

    // User is notified again when someone re-likes their post after unliking it (provided the cooldown has passed and the previous notification wasn't read)

    // User is not notified if someone toggles their like on a post within 10 minutes of the previous toggle

    // User is notified again if someone re-likes their post after the 10-minute cooldown window has elapsed

    // User is not notified again for a re-like if they have already read the previous 'like' notification for that post

    // User cannot see duplicate identical notification records in their notification feed list

    // Unauthenticated requests cannot trigger a like action or generate a notification

}
