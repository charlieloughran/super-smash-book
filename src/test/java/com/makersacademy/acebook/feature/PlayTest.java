package com.makersacademy.acebook.feature;

import com.makersacademy.acebook.config.TestSecurityConfiguration;
import com.makersacademy.acebook.model.Friendship;
import com.makersacademy.acebook.model.Notification;
import com.makersacademy.acebook.model.User;
import com.makersacademy.acebook.repository.FriendshipRepository;
import com.makersacademy.acebook.repository.NotificationRepository;
import com.makersacademy.acebook.repository.UserRepository;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import net.datafaker.Faker;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.StreamSupport;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.assertj.core.api.Assertions.assertThat;

@ActiveProfiles("test")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class PlayTest {

    @LocalServerPort
    int port;

    @Autowired
    UserRepository userRepository;

    @Autowired
    FriendshipRepository friendshipRepository;

    @Autowired
    NotificationRepository notificationRepository;

    private BrowserHelper browserHelper;
    private Page page;
    Faker faker;
    User challenger;



    @BeforeEach
    public void setup() {

        //Saving a test user that we will use throughout the tests
        //The test user is always signed in (see TestSecurityConfiguration), so their email must match
        challenger = new User(TestSecurityConfiguration.TEST_USER_EMAIL);
        userRepository.save(challenger);


        faker = new Faker();
        browserHelper = new BrowserHelper(port);
        page = browserHelper.page();
    }

    @AfterEach
    public void tearDown() {
        notificationRepository.deleteAll();
        friendshipRepository.deleteAll();
        userRepository.deleteAll();

        if (browserHelper != null) {
            browserHelper.close();
        }
    }

    @Test
    public void oneUserCanChallengeAnotherPlayer() {
        challenger.setName("Challenger User");
        userRepository.save(challenger);

        User targetFriend = new User("jon");
        targetFriend.setName("Target Friend");
        userRepository.save(targetFriend);

        Friendship acceptedFriendship = new Friendship();
        acceptedFriendship.setUser(challenger);
        acceptedFriendship.setFriend(targetFriend);
        acceptedFriendship.setAccepted(true);
        acceptedFriendship.setCreatedAt(LocalDateTime.now());
        friendshipRepository.save(acceptedFriendship);

        System.out.println("Challenger ID: " + challenger.getId() + " (" + challenger.getUsername() + ")");
        System.out.println("TargetFriend ID: " + targetFriend.getId() + " (" + targetFriend.getUsername() + ")");
        System.out.println("Friendship saved: " + acceptedFriendship.getId() + ", accepted=" + acceptedFriendship.isAccepted());

        String baseUrl = "http://localhost:" + port;

        page.navigate(baseUrl + "/users/" + targetFriend.getId());
        System.out.println("Current URL: " + page.url());
        System.out.println("Body text: " + page.locator("body").innerText());
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Challenge ")).click();

        page.waitForURL(baseUrl + "/play");
        assertThat(page).hasURL(baseUrl + "/play");

        List<Notification> savedNotifications = StreamSupport
                .stream(notificationRepository.findAll().spliterator(), false)
                .toList();
        assertThat(savedNotifications).hasSize(1);

        Notification saved = savedNotifications.getFirst();
        assertThat(saved.getRecipient().getId()).isEqualTo(targetFriend.getId());
        assertThat(saved.getInteractor().getId()).isEqualTo(challenger.getId());
    }
}