package com.makersacademy.acebook.feature;

import com.makersacademy.acebook.model.Like;
import com.makersacademy.acebook.model.Post;
import com.makersacademy.acebook.model.User;
import com.makersacademy.acebook.repository.LikeRepository;
import com.makersacademy.acebook.repository.PostRepository;
import com.makersacademy.acebook.repository.UserRepository;
import com.makersacademy.acebook.service.LikeService;
import com.microsoft.playwright.Page;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;

@ActiveProfiles("test")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class LikeTest {
    @LocalServerPort
    int port;

    @Autowired
    UserRepository userRepository;

    @Autowired
    PostRepository postRepository;

    @Autowired
    LikeRepository likeRepository;

    @Autowired
    LikeService likeService;

    BrowserHelper browserHelper;
    Page page;

    @BeforeEach
    public void setup() {
        browserHelper = new BrowserHelper(port);
        page = browserHelper.page();
    }

    @AfterEach
    public void tearDown() {
        postRepository.deleteAll();
        userRepository.deleteAll();
        likeRepository.deleteAll();
        browserHelper.close();
    }

    @Test
    public void userCanLikeAPostOfAnotherUser(){

        User userOfPost = new User("user1");
        userRepository.save(userOfPost);

        User userOfLike = new User("user2");
        userRepository.save(userOfLike);

        Post post = new Post("Hello World", userOfPost, LocalDateTime.of(2026, 11, 30, 14, 30));
        postRepository.save(post);

        likeService.toggleLike(post.getId(), userOfLike);

        Optional<Like> savedLike = likeRepository.findByPostAndUser(post, userOfLike);
        assertThat(savedLike).isPresent();

    }

    @Test
    public void userCanUnlikeAPostOfAnotherUser(){

        User userOfPost = new User("user1");
        userRepository.save(userOfPost);

        User userOfLike = new User("user2");
        userRepository.save(userOfLike);

        Post post = new Post("Hello World", userOfPost, LocalDateTime.of(2026, 11, 30, 14, 30));
        postRepository.save(post);

        likeService.toggleLike(post.getId(), userOfLike);
        likeService.toggleLike(post.getId(), userOfLike);

        Optional<Like> savedLike = likeRepository.findByPostAndUser(post, userOfLike);
        assertThat(savedLike).isNotPresent();
    }
//
    @Test
    public void userCanRelikeAPostOfAnotherUser(){

        User userOfPost = new User("user1");
        userRepository.save(userOfPost);

        User userOfLike = new User("user2");
        userRepository.save(userOfLike);

        Post post = new Post("Hello World", userOfPost, LocalDateTime.of(2026, 11, 30, 14, 30));
        postRepository.save(post);

        likeService.toggleLike(post.getId(), userOfLike);
        likeService.toggleLike(post.getId(), userOfLike);
        likeService.toggleLike(post.getId(), userOfLike);


        Optional<Like> savedLike = likeRepository.findByPostAndUser(post, userOfLike);
        assertThat(savedLike).isPresent();
    }

    @Test
    public void userCanLikeDifferentUsersPosts(){

        User userOfPost1 = new User("user1");
        userRepository.save(userOfPost1);

        User userOfPost2 = new User("user2");
        userRepository.save(userOfPost2);

        User userOfLike = new User("user3");
        userRepository.save(userOfLike);

        Post post1 = new Post("Hello World", userOfPost1, LocalDateTime.of(2026, 11, 30, 14, 30));
        postRepository.save(post1);

        Post post2 = new Post("It's me again", userOfPost2, LocalDateTime.of(2026, 11, 30, 14, 30));
        postRepository.save(post2);

        likeService.toggleLike(post1.getId(), userOfLike);
        likeService.toggleLike(post2.getId(), userOfLike);


        Optional<Like> savedLike1 = likeRepository.findByPostAndUser(post1, userOfLike);
        Optional<Like> savedLike2 = likeRepository.findByPostAndUser(post2, userOfLike);

        assertThat(savedLike1).isPresent();
        assertThat(savedLike2).isPresent();
    }

    @Test
    public void userCanLikeMultiplePostsByTheSameUsers(){

        User userOfPost = new User("user1");
        userRepository.save(userOfPost);

        User userOfLike = new User("user3");
        userRepository.save(userOfLike);

        Post post1 = new Post("Hello World", userOfPost, LocalDateTime.of(2026, 11, 30, 14, 30));
        postRepository.save(post1);

        Post post2 = new Post("It's me again", userOfPost, LocalDateTime.of(2026, 11, 30, 14, 30));
        postRepository.save(post2);

        likeService.toggleLike(post1.getId(), userOfLike);
        likeService.toggleLike(post2.getId(), userOfLike);


        Optional<Like> savedLike1 = likeRepository.findByPostAndUser(post1, userOfLike);
        Optional<Like> savedLike2 = likeRepository.findByPostAndUser(post2, userOfLike);

        assertThat(savedLike1).isPresent();
        assertThat(savedLike2).isPresent();
    }

      @Test
      public void userCanLikeTheirOwnPost() {
          User user = new User("user1");
          userRepository.save(user);

          Post post1 = new Post("Hello World", user, LocalDateTime.of(2026, 11, 30, 14, 30));
          postRepository.save(post1);

          Post post2 = new Post("It's me again", user, LocalDateTime.of(2026, 11, 30, 14, 30));
          postRepository.save(post2);

          likeService.toggleLike(post1.getId(), user);
          likeService.toggleLike(post2.getId(), user);

          Optional<Like> savedLike1 = likeRepository.findByPostAndUser(post1, user);
          Optional<Like> savedLike2 = likeRepository.findByPostAndUser(post2, user);

          assertThat(savedLike1).isPresent();
          assertThat(savedLike2).isPresent();
      }
//
//    @Test
//    public void userCannotLikeAPostMoreThanOnce(){
//        Post post = new Post("1", "Hello World", user, Loc);
//
//        assertEquals(1, post.getLikeCount());
//    }
//
//    @Test
//    public void likeCountCannotBeNegative(){
//        Post post = new Post("1", "Hello World");
//
//
//        assertEquals(0, post.getLikeCount());
//    }
}
