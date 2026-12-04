package com.makersacademy.acebook.feature;

import com.makersacademy.acebook.config.TestSecurityConfiguration;
import com.makersacademy.acebook.model.Post;
import com.makersacademy.acebook.model.User;
import com.makersacademy.acebook.repository.CommentRepository;
import com.makersacademy.acebook.repository.LikeRepository;
import com.makersacademy.acebook.repository.PostRepository;
import com.makersacademy.acebook.repository.UserRepository;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDateTime;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

@ActiveProfiles("test")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class ViewUserProfileTest {
    @LocalServerPort
    int port;

    @Autowired
    UserRepository userRepository;

    @Autowired
    PostRepository postRepository;

    @Autowired
    CommentRepository commentRepository;

    @Autowired
    LikeRepository likeRepository;

    BrowserHelper browserHelper;
    Page page;

    @BeforeEach
    public void setup() {
        User currentUser = new User(TestSecurityConfiguration.TEST_USER_EMAIL);
        currentUser.setName("Test User");
        userRepository.save(currentUser);
        browserHelper = new BrowserHelper(port);
        page = browserHelper.page();
    }

    @AfterEach
    public void tearDown() {
        likeRepository.deleteAll();
        commentRepository.deleteAll();
        postRepository.deleteAll();
        userRepository.deleteAll();
        browserHelper.close();
    }

    @Test
    public void clickingAuthorNameOnPostOpensProfile() {
        User author = new User("jon@example.com");
        author.setName("Jon");
        userRepository.save(author);

        Post post = new Post("Hello from Jon", author, LocalDateTime.of(2026, 12, 2, 14, 14));
        post.setUser(author);
        postRepository.save(post);

        browserHelper.visit("/posts");
        page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("Jon")).first().click();

        assertThat(page).hasURL(browserHelper.url("/users/" + author.getId()));
        assertThat(page.locator("h1")).containsText("Jon");
        assertThat(page.locator("body")).containsText("jon@example.com");
    }

    @Test
    public void showsUserPostsNewestFirst() {
        User author = new User("charlie@example.com");
        author.setName("Charlie");
        userRepository.save(author);

        Post olderPost = new Post("Older Charlie post", author, LocalDateTime.of(2026, 12, 2, 14, 14));
        olderPost.setUser(author);
        olderPost.setCreatedAt(LocalDateTime.now().minusHours(2));

        Post newerPost = new Post("Newer Charlie post", author, LocalDateTime.of(2026, 12, 2, 14, 14));
        newerPost.setUser(author);
        newerPost.setCreatedAt(LocalDateTime.now().minusMinutes(5));

        postRepository.save(olderPost);
        postRepository.save(newerPost);

        browserHelper.visit("/users/" + author.getId());

        String bodyText = page.locator("body").innerText();
        assertThat(page.locator("body")).containsText("Newer Charlie post");
        assertThat(page.locator("body")).containsText("Older Charlie post");
        org.junit.jupiter.api.Assertions.assertTrue(
                bodyText.indexOf("Newer Charlie post") < bodyText.indexOf("Older Charlie post"),
                "Expected newer post to appear before older post"
        );
    }

    @Test
    public void showsAddFriendButtonOnAnotherUsersProfile() {
        User otherUser = new User("charlie@example.com");
        otherUser.setName("Charlie");
        userRepository.save(otherUser);

        browserHelper.visit("/users/" + otherUser.getId());

        assertThat(page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Add friend"))).isVisible();
    }

    @Test
    public void hidesAddFriendButtonOnOwnProfile() {
        User currentUser = userRepository.findUserByUsername(TestSecurityConfiguration.TEST_USER_EMAIL)
                .orElseThrow();
        browserHelper.visit("/users/" + currentUser.getId());
        assertThat(page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Add friend"))).isHidden();
    }

    @Test
    public void showsFriendlyNotFoundMessageForMissingUser() {
        browserHelper.visit("/users/99999");

        assertThat(page.locator("body")).containsText("User not found");
        assertThat(page.locator("body")).containsText("That profile does not exist or may have been removed.");
    }
}