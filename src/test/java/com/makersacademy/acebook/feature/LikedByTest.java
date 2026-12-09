package com.makersacademy.acebook.feature;

import com.makersacademy.acebook.config.TestSecurityConfiguration;
import com.makersacademy.acebook.model.Post;
import com.makersacademy.acebook.model.User;
import com.makersacademy.acebook.repository.LikeRepository;
import com.makersacademy.acebook.repository.PostRepository;
import com.makersacademy.acebook.repository.UserRepository;
import com.makersacademy.acebook.service.LikeService;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

@ActiveProfiles("test")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class LikedByTest {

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

        User signedInUser = new User(TestSecurityConfiguration.TEST_USER_EMAIL);
        userRepository.save(signedInUser);
    }

    @AfterEach
    public void tearDown() {
        likeRepository.deleteAll();
        postRepository.deleteAll();
        userRepository.deleteAll();
        browserHelper.close();
    }

    @Test
    public void showsNoLikesYetWhenPostHasZeroLikes() {
        User author = new User("author1");
        userRepository.save(author);
        Post post = new Post("Zero likes post", author, LocalDateTime.of(2026, 11, 30, 14, 30));
        postRepository.save(post);
        page.navigate("http://localhost:" + port + "/posts");
        page.locator("#likes-toggle-" + post.getId()).click();
        String listText = page.locator("#likes-list-" + post.getId()).innerText();
        assertThat(listText).contains("No likes yet.");
    }

    @Test
    public void showsSingleLikerAndLinksToTheirProfile() {
        User author = new User("author1");
        userRepository.save(author);
        User liker = new User("liker1");
        userRepository.save(liker);
        Post post = new Post("One like post", author, LocalDateTime.of(2026, 11, 30, 14, 30));
        postRepository.save(post);
        likeService.toggleLike(post.getId(), liker);
        page.navigate("http://localhost:" + port + "/posts");
        page.locator("#likes-toggle-" + post.getId()).click();
        Locator likesList = page.locator("#likes-list-" + post.getId());
        assertThat(likesList.innerText()).contains("liker1");
        page.locator("#liker-" + post.getId() + "-" + liker.getId()).click();
        assertThat(page.url()).contains("/users/" + liker.getId());
    }

    @Test
    public void showsAllLikersWhenPostHasMultipleLikes() {
        User author = new User("author1");
        userRepository.save(author);
        User liker1 = new User("liker1");
        userRepository.save(liker1);
        User liker2 = new User("liker2");
        userRepository.save(liker2);
        Post post = new Post("Multiple likes post", author, LocalDateTime.of(2026, 11, 30, 14, 30));
        postRepository.save(post);
        likeService.toggleLike(post.getId(), liker1);
        likeService.toggleLike(post.getId(), liker2);
        page.navigate("http://localhost:" + port + "/posts");
        page.locator("#likes-toggle-" + post.getId()).click();
        String listText = page.locator("#likes-list-" + post.getId()).innerText();
        assertThat(listText).contains("liker1");
        assertThat(listText).contains("liker2");
    }
}