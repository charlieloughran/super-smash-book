package com.makersacademy.acebook.feature;

import com.makersacademy.acebook.config.TestSecurityConfiguration;
import com.makersacademy.acebook.model.Comment;
import com.makersacademy.acebook.model.Post;
import com.makersacademy.acebook.model.User;
import com.makersacademy.acebook.repository.CommentRepository;
import com.makersacademy.acebook.repository.PostRepository;
import com.makersacademy.acebook.repository.UserRepository;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import net.datafaker.Faker;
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
public class CommentTest {
//    Below all copied from existing tests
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
    @Autowired
    private CommentRepository commentRepository;

    @BeforeEach
    public void setup(){
        browserHelper = new BrowserHelper(port);
        page = browserHelper.page();
        faker = new Faker();
        testUser = new User(TestSecurityConfiguration.TEST_USER_EMAIL);
        userRepository.save(testUser);
        testPost = new Post();
        testPost.setUser(testUser);
        testPost.setContent("Big ol test post");
        postRepository.save(testPost);
    }
    @AfterEach
    public void tearDown(){
        commentRepository.deleteAll();
        postRepository.deleteAll();
        userRepository.deleteAll();
        browserHelper.close();
    }
//Actual tests
    @Test
    public void testUserCanCommentOnPost(){
        String commentContent = faker.lorem().sentence();
        browserHelper.visit("/posts");
        openComments();
        page.locator("#comment-content-" + testPost.getId()).fill(commentContent);
        page.locator("#submit-comment-" + testPost.getId()).click();
        Locator comments = page.locator("#comments-" + testPost.getId());
        assertThat(comments).containsText(commentContent);
        assertThat(comments).containsText(TestSecurityConfiguration.TEST_USER_EMAIL);
    }

    @Test
    public void testBlankCommentIsRejected(){
        browserHelper.visit("/posts");
        openComments();
        page.locator("#comment-content-" + testPost.getId()).fill(" ");
        page.locator("#submit-comment-" + testPost.getId()).click();
        assertThat(page.locator("#comment-error")).hasText("Comment can't be empty.");
        assertThat(page.locator("#comments-" + testPost.getId() + " li")).hasCount(0);
    }

    // edit and delete tests

    private Comment createComment(User author, String content){
        Comment comment = new Comment();
        comment.setContent(content);
        comment.setPost(testPost);
        comment.setUser(author);
        return commentRepository.save(comment);
    }

    @Test
    public void userCanEditTheirComment(){
        Comment comment = createComment(testUser, "Here is my comment");
        browserHelper.visit("/posts");
        openComments();
        page.locator("#edit-comment-toggle-" + comment.getId()).click();
        page.locator("#edit-comment-content-" + comment.getId()).fill("I've edited this comment");
        page.locator("#save-comment-" + comment.getId()).click();
        Locator editedComment = page.locator("#comment-" + comment.getId());
        assertThat(editedComment).containsText("I've edited this comment");
        assertThat(editedComment).containsText("(edited)");
    }

    @Test
    public void userCanDeleteTheirComment(){
        Comment comment = createComment(testUser, "Delete me");
        browserHelper.visit("/posts");
        openComments();
        page.locator("#comment-menu-toggle-" + comment.getId()).click();
        page.locator("#delete-comment-" + comment.getId()).click();
        assertThat(page.locator("#comment-" + comment.getId())).hasCount(0);
    }

    @Test
    public void userCannotEditOrDeleteOthersComments(){
        User otherUser = new User ("supermario@gmail.com");
        userRepository.save(otherUser);
        Comment comment = createComment(otherUser, "Not yours");
        browserHelper.visit("/posts");
        assertThat(page.locator("#comment-" + comment.getId())).containsText("Not yours");
        assertThat(page.locator("#edit-comment-toggle-" + comment.getId())).hasCount(0);
        assertThat(page.locator("#delete-comment-" + comment.getId())).hasCount(0);
    }
    private void openComments(){
        page.locator("#comments-toggle-" + testPost.getId()).click();
    }

    //comments hidden until open
    @Test
    public void commentsAreCollapsedByDefault(){
        Comment comment = createComment(testUser, "Hidden at first");
        browserHelper.visit("/posts");
        assertThat(page.locator("#comments-toggle-" + testPost.getId())).hasText("Comments (1)");
        assertThat(page.locator("#comment-" + comment.getId())).isHidden();
    }

    //clicking toggle open comments, click again to close
    @Test
    public void toggleOpensAndClosesComments(){
        Comment comment = createComment(testUser, "Now you can see my comment");
        browserHelper.visit("/posts");
        openComments();
        assertThat(page.locator("#comment-" + comment.getId())).isVisible();
        openComments();
        assertThat(page.locator("#comment-" + comment.getId())).isHidden();
    }

    //after posting, comments still visible so you can see yours
    @Test
    public void commentsStayOpenAfterPosting(){
        browserHelper.visit("/posts");
        openComments();
        page.locator("#comment-content-" + testPost.getId()).fill("Eyooo");
        page.locator("#submit-comment-" + testPost.getId()).click();
        assertThat(page.locator("#comments-" + testPost.getId())).isVisible();
        assertThat(page.locator("#comments-" + testPost.getId())).containsText("Eyooo");
    }
}
