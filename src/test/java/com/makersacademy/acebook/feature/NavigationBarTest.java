package com.makersacademy.acebook.feature;

import com.makersacademy.acebook.config.TestSecurityConfiguration;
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
public class NavigationBarTest {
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
        User testUser = new User(TestSecurityConfiguration.TEST_USER_EMAIL);
        testUser.setName("Test User");
        userRepository.save(testUser);
    }

    @AfterEach
    public void tearDown() {
        postRepository.deleteAll();
        userRepository.deleteAll();
        browserHelper.close();
    }

    @Test
    public void clickingFeedGoesToPosts() {
        browserHelper.visit("/users/search");
        page.getByText("Feed").click();
        assertThat(page).hasURL(browserHelper.url("/posts"));
    }

    @Test
    public void clickingFriendsGoesToFriends() {
        browserHelper.visit("/posts");
        page.locator("header").getByText("Friends").click();
        assertThat(page).hasURL(browserHelper.url("/friends"));
    }

    @Test
    public void clickingChatGoesToMessagesInbox() {
        browserHelper.visit("/posts");
        page.locator("header").getByText("Chat").click();
        assertThat(page).hasURL(browserHelper.url("/messages"));
        assertThat(page.getByText("No chats yet")).isVisible();
    }

    @Test
    public void clickingNotificationsGoesToNotifications() {
        browserHelper.visit("/posts");
        page.getByText("Notifications").click();
        assertThat(page).hasURL(browserHelper.url("/notifications"));
    }

    @Test
    public void searchingInNavBarGoesToSearchResults() {
        browserHelper.visit("/posts");
        page.locator("input[name='query']").fill("test");
        page.getByText("Search").click();
        assertThat(page).hasURL(browserHelper.url("/users/search?query=test"));
    }
}