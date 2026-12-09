package com.makersacademy.acebook.feature;

import com.makersacademy.acebook.config.TestSecurityConfiguration;
import com.makersacademy.acebook.model.Friendship;
import com.makersacademy.acebook.model.Post;
import com.makersacademy.acebook.model.User;
import com.makersacademy.acebook.repository.FriendshipRepository;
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
public class FeedFilterTest {
    @LocalServerPort
    int port;

    @Autowired
    UserRepository userRepository;

    @Autowired
    PostRepository postRepository;

    @Autowired
    FriendshipRepository friendshipRepository;

    BrowserHelper browserHelper;
    Page page;
    User testUser;
    User friend;
    User stranger;
    Friendship friendship;
    Post myPost;
    Post friendPost;
    Post strangerPost;

    @BeforeEach
    public void setup(){
        browserHelper = new BrowserHelper(port);
        page = browserHelper.page();

        testUser = userRepository.save(new User(TestSecurityConfiguration.TEST_USER_EMAIL));
        friend = userRepository.save(new User("friend@gmail.com"));
        stranger = userRepository.save(new User("randoguy@gmail.com"));

        friendship = new Friendship(testUser, friend);
        friendship.setAccepted(true);
        friendshipRepository.save(friendship);

        myPost = savePost(testUser, "This is my post");
        friendPost = savePost(friend, "This is my friends post");
        strangerPost = savePost(stranger, "This is a strangers post");
    }

    @AfterEach
    public void tearDown(){
        postRepository.deleteAll();
        friendshipRepository.deleteAll();
        userRepository.deleteAll();
        browserHelper.close();
    }

    private Post savePost(User author, String content){
        Post post = new Post();
        post.setUser(author);
        post.setContent(content);
        return postRepository.save(post);
    }

    @Test
    public void friendsFeedShowsOnlyFriendsAndOwnPosts(){
        browserHelper.visit("/posts?filter=friends");
        assertThat(page.locator("#post-" + friendPost.getId())).isVisible();
        assertThat(page.locator("#post-" + myPost.getId())).isVisible();
        assertThat(page.locator("#post-" + strangerPost.getId())).hasCount(0);
    }

    @Test
    public void toggleSwitchesBetweenEveryoneAndFriends(){
        browserHelper.visit("/posts");
        assertThat(page.locator("#post-" + strangerPost.getId())).isVisible();

        page.locator("#filter-friends").click();
        assertThat(page.locator("#post-" + strangerPost.getId())).hasCount(0);

        page.locator("#filter-everyone").click();
        assertThat(page.locator("#post-" + strangerPost.getId())).isVisible();
    }

    @Test
    public void noFriendsShowsFindPeopleLink(){
        friendshipRepository.delete(friendship);
        browserHelper.visit("/posts?filter=friends");
        assertThat(page.locator("#no-friends-message")).isVisible();
        assertThat(page.locator("#find-people-link")).hasAttribute("href", "/users/search");
    }
}
