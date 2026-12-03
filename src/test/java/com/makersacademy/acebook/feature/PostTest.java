package com.makersacademy.acebook.feature;

import com.makersacademy.acebook.config.TestSecurityConfiguration;
import com.makersacademy.acebook.model.Post;
import com.makersacademy.acebook.model.User;
import com.makersacademy.acebook.repository.PostRepository;
import com.makersacademy.acebook.repository.UserRepository;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.FilePayload;
import net.datafaker.Faker;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.DirectoryNotEmptyException;
import java.nio.file.Files;
import java.nio.file.Path;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;

// RANDOM_PORT starts the app on a free port for these tests, so you don't need to run it yourself
@ActiveProfiles("test")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class PostTest {
    @LocalServerPort
    int port;

    @Autowired
    public UserRepository userRepository;

    @Autowired
    public PostRepository postRepository;

    BrowserHelper browserHelper;
    Page page;
    Faker faker;
    Post testPost;
    User testUser;
    Path avatarFileForCleanup;

    //This block will run before each test and allows you to set-up your test data
    /* CHALLENGE: keep expanding/adapting this block to meet the needs of your tests
    /   - when you create your own test suites, work with some new BeforeEach/AfterEach flows as well
        - you can also investigate BeforeAll and AfterAll blocks as well for other types of operations and testing set-ups */
    @BeforeEach
    public void setup() {
        browserHelper = new BrowserHelper(port);
        page = browserHelper.page();
        faker = new Faker();

        //Saving a test user that we will use throughout the tests
        //The test user is always signed in (see TestSecurityConfiguration), so their email must match
        testUser = new User(TestSecurityConfiguration.TEST_USER_EMAIL);
        userRepository.save(testUser);

        //Creating a post linked to this test user
        testPost = new Post();
        testPost.setUser(testUser);
        testPost.setContent("This is a test post");
        postRepository.save(testPost);
    }

    //This block will run after each test
    @AfterEach
    public void tearDown() throws IOException {
        if (avatarFileForCleanup != null) {
            Files.deleteIfExists(avatarFileForCleanup);
            try {
                Files.deleteIfExists(avatarFileForCleanup.getParent());
            } catch (DirectoryNotEmptyException ignored) {
            }
        }

        //Clean up the test data after each test
        postRepository.deleteAll();
        userRepository.deleteAll();

        /*This will close the browser used for the test.
        * CHALLENGE: What do you think would happen if you omit this line?
        * By default Playwright runs the browser without showing a window - can you find a way to watch it while a test runs?
        * Can you think of a scenario where that might work in your favour/show you something useful?*/
        browserHelper.close();
    }

    @Test
    public void testIndexPageShowsAllPosts() {
        browserHelper.visit("/posts");

        assertThat(page.locator(".posts-list")).containsText(testPost.getContent());
    }

    @Test
    public void testUserCanCreateNewPost() {
        String newPostContent = faker.lorem().sentence();
        browserHelper.visit("/posts");

        page.locator("#new-post-content").fill(newPostContent);
        page.locator("#submit-new-post").click();

        assertThat(page.locator(".posts-list")).containsText(newPostContent);
    }

    @Test
    public void testCannotPostIfLoggedInUserDoesNotExist() {
        browserHelper.visit("/posts");

        userRepository.delete(testUser);

        page.locator("#new-post-content").fill("This is a new test post");
        page.locator("#submit-new-post").click();

        assertThat(page.locator("#error-message")).hasText("User not found");

    }

    @Test
    public void testUploadedAvatarAndDisplayNameAppearOnProfileAndPost() throws IOException {
        String displayName = "Test Display Name";
        testUser.setName(displayName);
        userRepository.save(testUser);

        avatarFileForCleanup = Path.of("user-photos", testUser.getId().toString(), "avatar.png");
        browserHelper.visit("/users/profile");
        uploadAvatar("avatar.png", "image/png", pngImage());

        String avatarUrl = "/user-photos/" + testUser.getId() + "/avatar.png";
        assertThat(page.locator(".profile-avatar")).hasAttribute("src", avatarUrl);
        assertEquals(512, page.locator(".profile-avatar").evaluate("image => image.naturalWidth"));
        assertEquals(256, page.locator(".profile-avatar").evaluate("image => image.naturalHeight"));

        browserHelper.visit("/posts");
        assertThat(page.locator("#post-" + testPost.getId() + " .post-author-name"))
                .hasText(displayName);
        assertThat(page.locator("#post-" + testPost.getId() + " .post-author-avatar"))
                .hasAttribute("src", avatarUrl);
    }

    @Test
    public void testFeedUsesUsernameAndDefaultAvatarWhenUserDetailsAreMissing() {
        Post postWithoutUser = new Post();
        postWithoutUser.setContent("Post without an associated user");
        postRepository.save(postWithoutUser);

        browserHelper.visit("/users/profile");
        assertThat(page.locator(".profile-avatar"))
                .hasAttribute("src", "/images/default-pic.jpg");

        browserHelper.visit("/posts");

        assertThat(page.locator("#post-" + testPost.getId() + " .post-author-name"))
                .hasText(testUser.getUsername());
        assertThat(page.locator("#post-" + testPost.getId() + " .post-author-avatar"))
                .hasAttribute("src", "/images/default-pic.jpg");
        assertThat(page.locator("#post-" + postWithoutUser.getId() + " .post-author-name"))
                .hasText("Deleted user");
        assertThat(page.locator("#post-" + postWithoutUser.getId() + " .post-author-avatar"))
                .hasAttribute("src", "/images/default-pic.jpg");
    }

    @Test
    public void testEmptyAndUnsupportedUploadsDoNotReplaceSavedAvatar() throws IOException {
        avatarFileForCleanup = Path.of("user-photos", testUser.getId().toString(), "avatar.png");
        browserHelper.visit("/users/profile");
        uploadAvatar("avatar.png", "image/png", pngImage());
        String savedAvatarPath = userRepository.findById(testUser.getId()).orElseThrow().getImage_url();

        uploadAvatar("empty.png", "image/png", new byte[0]);
        assertThat(page.locator("#avatar-error"))
                .hasText("Choose a supported PNG, JPEG, or GIF image.");
        assertEquals(savedAvatarPath,
                userRepository.findById(testUser.getId()).orElseThrow().getImage_url());

        uploadAvatar("not-an-image.png", "image/png", "not an image".getBytes());
        assertThat(page.locator("#avatar-error"))
                .hasText("Choose a supported PNG, JPEG, or GIF image.");
        assertEquals(savedAvatarPath,
                userRepository.findById(testUser.getId()).orElseThrow().getImage_url());
    }

    private void uploadAvatar(String fileName, String mimeType, byte[] contents) {
        page.locator("#avatar").setInputFiles(new FilePayload(fileName, mimeType, contents));
        page.locator("#upload-avatar").click();
    }

    private byte[] pngImage() throws IOException {
        BufferedImage image = new BufferedImage(1024, 512, BufferedImage.TYPE_INT_RGB);
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        ImageIO.write(image, "png", output);
        return output.toByteArray();
    }
}
