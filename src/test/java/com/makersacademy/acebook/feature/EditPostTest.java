package com.makersacademy.acebook.feature;

import com.makersacademy.acebook.config.TestSecurityConfiguration;
import com.makersacademy.acebook.model.Post;
import com.makersacademy.acebook.model.User;
import com.makersacademy.acebook.repository.CommentRepository;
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

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

@ActiveProfiles("test")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class EditPostTest {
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
    User testUser;

    @BeforeEach
    public void setup() {
        browserHelper = new BrowserHelper(port);
        page = browserHelper.page();
        testUser = new User(TestSecurityConfiguration.TEST_USER_EMAIL);
        testUser.setName("Test User");
        userRepository.save(testUser);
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
    public void userCanEditOwnPost() {
        Post ownPost = new Post();
        ownPost.setUser(testUser);
        ownPost.setContent("Original post");
        postRepository.save(ownPost);

        browserHelper.visit("/posts");
        assertThat(page.locator("body")).containsText("Original post");

        page.locator("#post-menu-toggle-" + ownPost.getId()).click();
        page.locator("#edit-post-" + ownPost.getId()).click();
        page.locator("#content").fill("Updated post");
        page.locator("#save-edit-post").click();

        assertThat(page.locator("#post-" + ownPost.getId() + " .post-content")).hasText("Updated post");
        assertThat(page.locator("#edited-badge-" + ownPost.getId())).hasText("(edited)");
    }

    @Test
    public void userCannotEditAnotherUsersPost() {
        User otherUser = new User("other@example.com");
        otherUser.setName("Other User");
        userRepository.save(otherUser);

        Post otherPost = new Post();
        otherPost.setUser(otherUser);
        otherPost.setContent("Other user post");
        postRepository.save(otherPost);

        browserHelper.visit("/posts");
        assertThat(page.locator("body")).containsText("Other user post");
        assertThat(page.locator("#edit-post-" + otherPost.getId())).hasCount(0);

        browserHelper.visit("/posts/" + otherPost.getId() + "/edit");
        assertThat(page.locator("#post-error")).containsText("You can only edit your own posts.");
        assertThat(page.locator("#post-" + otherPost.getId() + " .post-content")).hasText("Other user post");
    }
}