package com.makersacademy.acebook.feature;

import com.makersacademy.acebook.model.Like;
import com.makersacademy.acebook.model.Post;
import com.makersacademy.acebook.model.User;
import com.makersacademy.acebook.repository.LikeRepository;
import com.makersacademy.acebook.repository.PostRepository;
import com.makersacademy.acebook.repository.UserRepository;
import com.microsoft.playwright.Page;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDateTime;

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
    public void canLikeAPost(){
        User userOfPost = new User("user1", true, "testUser");
        User userOfLike = new User("user2", true, "testUser2");
        Post post = new Post("Hello World", userOfPost, LocalDateTime.of(2026, 11, 30, 14, 30));
        Like like = new Like(userOfLike, post);

        post.addLike(like);

        assertEquals(1, post.getLikeCount());
    }

    @Test
    public void canUnlikeAPost(){
        Post post = new Post("1", "Hello World");


        assertEquals(0, post.getLikeCount());
    }

    @Test
    public void canRelikeAPost(){
        Post post = new Post("1", "Hello World");


        assertEquals(1, post.getLikeCount());
    }

    @Test
    public void canLikeMultiplePosts(){
        Post post1 = new Post("1", "First Post");
        Post post2 = new Post("2", "Second Post");

        // Update Like + 1 on Post 1


        // Update Like + 1 on Post 2

        assertEquals(1, post1.getLikeCount());
        assertEquals(1, post2.getLikeCount());
    }

    @Test
    public void userCannotLikeAPostMoreThanOnce(){
        Post post = new Post("1", "Hello World", user, Loc);

        assertEquals(1, post.getLikeCount());
    }

    @Test
    public void likeCountCannotBeNegative(){
        Post post = new Post("1", "Hello World");


        assertEquals(0, post.getLikeCount());
    }
}
