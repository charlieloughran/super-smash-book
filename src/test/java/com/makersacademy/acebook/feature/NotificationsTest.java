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


    // Generated notification contains type 'comment', the target postId, and the actorId of the user who commented

    @Test
    public void generatedNotificationIsOfTypeComment() {
        Comment comment = new Comment();
        comment.setContent("Great post!");
        comment.setPost(post);
        comment.setUser(interactor);
        commentRepository.save(comment);

        notificationService.createCommentNotification(recipient, interactor, post, comment);

        Notification notification = notificationRepository.findByCommentId(comment.getId())
                .orElseThrow(() -> new AssertionError("Expected notification for comment id " + comment.getId()));

        assertThat(notification.getNotificationType()).isEqualTo("comment");
        assertThat(notification.getPost().getId()).isEqualTo(post.getId());
        assertThat(notification.getInteractor().getId()).isEqualTo(interactor.getId());
    }

    // User receives separate 'comment' notifications when different users comment on the same post

    @Test
    public void userCanReceiveCommentsFromMultipleUsersOnSinglePost() {

        User firstInteractor = new User("commenter1@test.com");
        User secondInteractor = new User("commenter2@test.com");
        userRepository.save(firstInteractor);
        userRepository.save(secondInteractor);

        Comment firstComment = new Comment();
        firstComment.setContent("Nice!");
        firstComment.setPost(post);
        firstComment.setUser(firstInteractor);

        Comment secondComment = new Comment();
        secondComment.setContent("Awesome!");
        secondComment.setPost(post);
        secondComment.setUser(secondInteractor);

        commentRepository.save(firstComment);
        commentRepository.save(secondComment);

        notificationService.createCommentNotification(recipient, firstInteractor, post, firstComment);
        notificationService.createCommentNotification(recipient, secondInteractor, post, secondComment);

        Notification firstNotification = notificationRepository.findByCommentId(firstComment.getId())
                .orElseThrow(() -> new AssertionError("Expected notification for comment id " + firstComment.getId()));
        Notification secondNotification = notificationRepository.findByCommentId(secondComment.getId())
                .orElseThrow(() -> new AssertionError("Expected notification for comment id " + secondComment.getId()));

        assertThat(firstNotification.getId()).isNotEqualTo(secondNotification.getId());
        assertThat(firstNotification.getNotificationType()).isEqualTo("comment");
        assertThat(secondNotification.getNotificationType()).isEqualTo("comment");

    }

    // User can receive 'comment' notifications across multiple different posts they authored

    @Test
    public void userCanReceiveCommentNotificationsFromSameUserAcrossMultiplePosts(){

        Post new_post = new Post();
        new_post.setContent("Another post content");
        new_post.setUser(recipient);
        postRepository.save(new_post);

        Comment firstComment = new Comment();
        firstComment.setContent("Comment on first");
        firstComment.setPost(post);
        firstComment.setUser(interactor);

        Comment secondComment = new Comment();
        secondComment.setContent("Comment on second");
        secondComment.setPost(new_post);
        secondComment.setUser(interactor);

        commentRepository.save(firstComment);
        commentRepository.save(secondComment);

        notificationService.createCommentNotification(recipient, interactor, post, firstComment);
        notificationService.createCommentNotification(recipient, interactor, new_post, secondComment);

        Notification firstNotification = notificationRepository.findByCommentId(firstComment.getId())
                .orElseThrow(() -> new AssertionError("Expected notification for comment id " + firstComment.getId()));
        Notification secondNotification = notificationRepository.findByCommentId(secondComment.getId())
                .orElseThrow(() -> new AssertionError("Expected notification for comment id " + secondComment.getId()));

        assertThat(firstNotification.getPost().getId()).isEqualTo(post.getId());
        assertThat(secondNotification.getPost().getId()).isEqualTo(new_post.getId());

        assertThat(firstNotification.getId()).isNotEqualTo(secondNotification.getId());
        assertThat(firstNotification.getInteractor().getId()).isEqualTo(secondNotification.getInteractor().getId());

    }


    // User does not get notified when they comment on their own post

    @Test
    public void userDoesNotGetNotifiedWhenCommentTheirOwnPost(){

        Comment comment = new Comment();
        comment.setContent("My own comment");
        comment.setPost(post);
        comment.setUser(recipient);
        commentRepository.save(comment);

        notificationService.createCommentNotification(recipient, recipient, post, comment);

        assertThat(notificationRepository.findByCommentId(comment.getId())).isEmpty();

    }



    // User is not notified when someone deletes their comment

    @Test
    public void userIsNotNotifiedWhenSomeoneDeletesTheirComment() {
        Comment comment = new Comment();
        comment.setContent("To be deleted");
        comment.setPost(post);
        comment.setUser(recipient);
        commentRepository.save(comment);

        commentRepository.delete(comment);

        notificationService.createCommentNotification(recipient, recipient, post, comment);

        assertThat(notificationRepository.findByCommentId(comment.getId())).isEmpty();

    }




}
