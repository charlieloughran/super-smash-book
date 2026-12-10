package com.makersacademy.acebook.feature;

import com.makersacademy.acebook.config.TestSecurityConfiguration;
import com.makersacademy.acebook.model.Post;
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
public class MyProfileTest {
    @LocalServerPort
    int port;
    @Autowired
    UserRepository userRepository;
    @Autowired
    PostRepository postRepository;
    BrowserHelper browserHelper;
    Page page;
    User testUser;
    Post myPost;
    Post post;
    Post otherPost;

    @BeforeEach
    public void setup(){
        browserHelper = new BrowserHelper(port);
        page = browserHelper.page();

        //signed-in user with display name
        testUser = new User(TestSecurityConfiguration.TEST_USER_EMAIL);
        testUser.setName("Test User");
        userRepository.save(testUser);

        //other user, checking if their posts don't show on my profile
        User otherUser = new User("BigFakeEmail@gmail.com");
        userRepository.save(otherUser);

        post = new Post();
        post.setUser(testUser);
        post.setContent("My big post");
        postRepository.save(post);

        myPost = new Post();
        myPost.setUser(testUser);
        myPost.setContent("My big post");
        postRepository.save(myPost);

        otherPost = new Post();
        otherPost.setUser(otherUser);
        otherPost.setContent("Some other guys post");
        postRepository.save(otherPost);
    }

    @AfterEach
    public void tearDown(){
        postRepository.deleteAll();
        userRepository.deleteAll();
        browserHelper.close();
    }
//Main test - confirming the page actually is your profile
    @Test
    public void myPageShowsMyProfileAndMyPosts(){
        browserHelper.visit("/users/profile");
        assertThat(page.locator("#my-page-name")).hasText("Test User");
        assertThat(page.locator("#my-posts")).containsText("My big post");
        assertThat(page.locator("#my-posts")).not().containsText("Some other guys post");
    }

//Nav bar integration
    @Test
    public void navBarLinkToMyProfile(){
        browserHelper.visit("/posts");
        page.locator("#user-details").click();
        assertThat(page).hasURL(browserHelper.url("/users/profile"));
    }

//  Checking if we can click a profile author to go to their profile
    @Test
    public void clickNameOnPostsGoToProfilePage() {
        browserHelper.visit("/posts");
        page.locator("#post-author-" + post.getId()).click();
        assertThat(page).hasURL(browserHelper.url("/users/" + post.getUser().getId()));
    }

//    writing a bio shows it on profile
    @Test
    public void userCanAddBio(){
        browserHelper.visit("/users/profile");
        page.locator("#edit-bio-btn").click();
        page.locator("#bio-input").fill("It's-ah-me ah-Mariooo");
        page.locator("#save-bio").click();
        assertThat(page.locator("#my-page-bio")).hasText("It's-ah-me ah-Mariooo");
    }

    @Test
    public void userCanClearTheirBio(){
        testUser.setBio("Delete me");
        userRepository.save(testUser);
        browserHelper.visit("/users/profile");
        page.locator("#edit-bio-btn").click();
        page.locator("#bio-input").fill("");
        page.locator("#save-bio").click();
        assertThat(page.locator("#my-page-bio")).hasText("No bio yet.");
    }

    //Change display name
    @Test
    public void userCanChangeDisplayName(){
        browserHelper.visit("/users/update-profile");
        page.locator("#name-input").fill("Mario");
        page.locator("#save-name").click();
        assertThat(page.locator("#my-page-name")).hasText("Mario");
        browserHelper.visit("/posts");
        assertThat(page.locator("#post-author-" + myPost.getId())).hasText("Mario");
    }

    //rejects empty name
    @Test
    public void userRejectedDisplayName(){
        browserHelper.visit("/users/update-profile");
        page.locator("#name-input").fill(" ");
        page.locator("#save-name").click();
        assertThat(page.locator("#name-error")).hasText("Display name can't be empty.");
        assertThat(page.locator("#my-page-name")).hasText("Test User");
    }
}
