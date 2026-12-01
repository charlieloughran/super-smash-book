package com.makersacademy.acebook.feature;

import com.makersacademy.acebook.model.User;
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
public class UserSearchTest {
    @LocalServerPort
    int port;

    @Autowired
    UserRepository userRepository;

    @Autowired
    PostRepository postRepository;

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
        browserHelper.close();
    }

    @Test
    public void searchesUsersCaseInsensitivelyByPartialName() {
        User user = new User("jon@example.com");
        user.setName("Jon Lose");
        userRepository.save(user);
        browserHelper.visit("/users/search?query=jon");
        assertThat(page.locator("body")).containsText("Jon Lose");
    }

    @Test
    public void showsFriendlyMessageWhenNoUsersMatch() {
        browserHelper.visit("/users/search?query=nobody1234@fakemail.com");
        assertThat(page.locator("body")).containsText("No users found matching");
    }
}