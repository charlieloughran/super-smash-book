package com.makersacademy.acebook.feature;


import com.cloudinary.Cloudinary;
import com.cloudinary.Uploader;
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
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.nio.file.Path;
import java.util.Map;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.Mockito.when;

// RANDOM_PORT starts the app on a free port for these tests, so you don't need to run it yourself
@ActiveProfiles("test")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class ImageTest {
    @LocalServerPort
    int port;

    @Autowired
    public UserRepository userRepository;

    @Autowired
    public PostRepository postRepository;

    @MockitoBean
    Cloudinary cloudinary;

    @MockitoBean
    Uploader uploader;


    BrowserHelper browserHelper;
    Page page;
    Faker faker;
    Post testPost;
    User testUser;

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
    public void tearDown() {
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
    public void testUserCanCreateNewPostWithImage() throws Exception {
        String fakeUrl = "https://res.cloudinary.com/demo/image/upload/test-photo.jpg";
        when(cloudinary.uploader()).thenReturn(uploader);
        when(uploader.upload(any(byte[].class), anyMap()))
                .thenReturn(Map.of("secure_url", fakeUrl));

        String newPostContent = faker.lorem().sentence();
        browserHelper.visit("/posts/upload");

        page.locator("#new-post-content").fill(newPostContent);
        page.locator("#imageFile").setInputFiles(
                Path.of("src/test/resources/fixtures/test-photo.jpeg"));
        page.locator("#submit-new-post").click();

        assertThat(page.locator(".posts-list")).containsText(newPostContent);
        assertThat(page.locator(".posts-list img.post-image")).hasAttribute("src", fakeUrl);
    }

    @Test
    public void testUserCanUploadProfilePicture() throws Exception {
        String fakeUrl = "https://res.cloudinary.com/demo/image/upload/avatar.jpg";
        when(cloudinary.uploader()).thenReturn(uploader);
        when(uploader.upload(any(byte[].class), anyMap()))
                .thenReturn(Map.of("secure_url", fakeUrl));

        browserHelper.visit("/users/update-profile");

        page.locator("#avatar").setInputFiles(
                Path.of("src/test/resources/fixtures/test-photo.jpeg"));
        page.locator("#upload-avatar").click();

        assertThat(page.locator("img.profile-avatar")).hasAttribute("src", fakeUrl);
    }

    @Test
    public void testUserCanCreateNewPostWithoutImage() {
        String newPostContent = faker.lorem().sentence();
        browserHelper.visit("/posts/upload");

        page.locator("#new-post-content").fill(newPostContent);
        page.locator("#submit-new-post").click();

        assertThat(page.locator(".posts-list")).containsText(newPostContent);
        assertThat(page.locator(".posts-list .post-image")).hasCount(0);
    }

    @Test
    public void testUserCanCreateNewPostFromFeed() {
        String newPostContent = faker.lorem().sentence();
        browserHelper.visit("/posts");

        page.locator("#new-post-content").fill(newPostContent);
        page.locator("#submit-new-post").click();

        assertThat(page.locator(".posts-list")).containsText(newPostContent);
        assertThat(page.locator(".posts-list .post-image")).hasCount(0);
    }
    @Test
    public void testUploadedPhotoShowsOnMediaTab() throws Exception {
        String fakeUrl = "https://res.cloudinary.com/demo/image/upload/media-photo.jpg";
        when(cloudinary.uploader()).thenReturn(uploader);
        when(uploader.upload(any(byte[].class), anyMap()))
                .thenReturn(Map.of("secure_url", fakeUrl));

        browserHelper.visit("/posts/upload");

        page.locator("#new-post-content").fill("Post with a photo");
        page.locator("#imageFile").setInputFiles(
                Path.of("src/test/resources/fixtures/test-photo.jpeg"));
        page.locator("#submit-new-post").click();

        browserHelper.visit("/users/profile");
        page.locator("#filter-media").click();

        // The text-only post from setup() is left out, so only the photo shows
        assertThat(page.locator("#my-media .media-item")).hasCount(1);
        assertThat(page.locator("#my-media img.media-thumb")).hasAttribute("src", fakeUrl);
    }

    @Test
    public void testUploadedVideoShowsOnMediaTab() throws Exception {
        String fakeUrl = "https://res.cloudinary.com/demo/video/upload/media-clip.mp4";
        when(cloudinary.uploader()).thenReturn(uploader);
        when(uploader.upload(any(byte[].class), anyMap()))
                .thenReturn(Map.of("secure_url", fakeUrl));

        browserHelper.visit("/posts/upload");

        page.locator("#new-post-content").fill("Post with a video");
        page.locator("#imageFile").setInputFiles(
                Path.of("src/test/resources/fixtures/toad.mp4"));
        page.locator("#submit-new-post").click();

        browserHelper.visit("/users/profile");
        page.locator("#filter-media").click();

        assertThat(page.locator("#my-media .media-item")).hasCount(1);
        assertThat(page.locator("#my-media video.media-thumb")).hasAttribute("src", fakeUrl);
    }
}
