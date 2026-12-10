package com.makersacademy.acebook.feature;


import com.makersacademy.acebook.config.TestSecurityConfiguration;
import com.makersacademy.acebook.model.Friendship;
import com.makersacademy.acebook.model.User;
import com.makersacademy.acebook.repository.FriendshipRepository;
import com.makersacademy.acebook.repository.UserRepository;
import com.makersacademy.acebook.service.FriendshipService;
import com.microsoft.playwright.Dialog;
import com.microsoft.playwright.Page;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ActiveProfiles("test")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class FriendshipTest {
    @LocalServerPort
    int port;
    @Autowired
    UserRepository userRepository;
    @Autowired
    FriendshipRepository friendshipRepository;
    BrowserHelper browserHelper;
    Page page;
    User currentUser;
    User mario;
    User luigi;
    User peach;
    Friendship acceptedFriendship;
    Friendship incomingRequest;
    Friendship outgoingRequest;
    @Autowired
    FriendshipService friendshipService;

    @BeforeEach
    public void setup() {
        browserHelper = new BrowserHelper(port);
        page = browserHelper.page();

        // signed-in user
        currentUser = new User(TestSecurityConfiguration.TEST_USER_EMAIL);
        currentUser.setName("Jon Lose");
        userRepository.save(currentUser);

        mario = new User("mario@nintendo.com");
        mario.setName("Mario");
        userRepository.save(mario);

        luigi = new User("luigi@nintendo.com");
        luigi.setName("Luigi");
        userRepository.save(luigi);

        peach = new User("peach@nintendo.com");
        peach.setName("Peach");
        userRepository.save(peach);

        // existing accepted friend
        acceptedFriendship = new Friendship();
        acceptedFriendship.setUser(currentUser);
        acceptedFriendship.setFriend(mario);
        acceptedFriendship.setAccepted(true);
        friendshipRepository.save(acceptedFriendship);

        // incoming pending request from Luigi to current user
        incomingRequest = new Friendship();
        incomingRequest.setUser(luigi);
        incomingRequest.setFriend(currentUser);
        incomingRequest.setAccepted(false);
        friendshipRepository.save(incomingRequest);

        // outgoing pending request from current user to Peach
        outgoingRequest = new Friendship();
        outgoingRequest.setUser(currentUser);
        outgoingRequest.setFriend(peach);
        outgoingRequest.setAccepted(false);
        friendshipRepository.save(outgoingRequest);
    }

    @AfterEach
    public void tearDown() {
        friendshipRepository.deleteAll();
        userRepository.deleteAll();
        browserHelper.close();
    }

    // Main test - checking friends and outgoing requests show up on /friends
    @Test
    public void friendsPageShowsFriendsAndOutgoingRequests() {
        browserHelper.visit("/friends");
        assertThat(page.locator("#friend-" + mario.getId())).containsText("Mario");
        assertThat(page.locator("#request-" + outgoingRequest.getId())).containsText("Peach");
    }

    // Clicking an accepted friend goes to their profile
    @Test
    public void clickingFriendGoesToTheirProfile() {
        browserHelper.visit("/friends");
        page.locator("#friend-" + mario.getId() + " a.pending-author").click();
        assertThat(page).hasURL(browserHelper.url("/users/" + mario.getId()));
    }

    // Accepting an incoming request adds them to your friends
    @Test
    public void userCanAcceptIncomingFriendRequest() {
        browserHelper.visit("/friends/requests");
        page.locator("#request-" + incomingRequest.getId() + " button", new Page.LocatorOptions().setHasText("ACCEPT")).click();
        assertThat(page).hasURL(browserHelper.url("/friends"));
        assertThat(page.locator("#friend-" + luigi.getId())).containsText("Luigi");
    }

    // Declining an incoming request removes it
    @Test
    public void userCanDeclineIncomingFriendRequest() {
        browserHelper.visit("/friends/requests");
        page.locator("#request-" + incomingRequest.getId() + " button", new Page.LocatorOptions().setHasText("DECLINE")).click();
        assertThat(page).hasURL(browserHelper.url("/friends"));
        assertThat(page.locator("#friend-" + luigi.getId())).not().isVisible();
    }

    // Cancelling an outgoing request removes it from outgoing requests
    @Test
    public void userCanCancelOutgoingFriendRequest() {
        browserHelper.visit("/friends");
        page.locator("#request-" + outgoingRequest.getId() + " button", new Page.LocatorOptions().setHasText("CANCEL REQUEST")).click();
        assertThat(page).hasURL(browserHelper.url("/friends"));
        assertThat(page.locator("#request-" + outgoingRequest.getId())).not().isVisible();
    }

    @Test
    public void userCanRemoveFriendFromFriendsList(){
        browserHelper.visit("/friends");
        page.onceDialog(Dialog::accept);
        page.locator("#remove-friend-" + mario.getId()).click();
        assertThat(page).hasURL(browserHelper.url("/friends"));
        assertThat(page.locator("#friend-" + mario.getId())).hasCount(0);
        assertTrue(friendshipRepository.findById(acceptedFriendship.getId()).isEmpty());
    }

    @Test
    public void userCanRemoveFriendFromTheirProfile(){
        browserHelper.visit("/users/" + mario.getId());
        page.onceDialog(Dialog::accept);
        page.locator("#remove-friend-profile").click();
        assertThat(page.locator("#friend-" + mario.getId())).hasCount(0);
        assertTrue(friendshipRepository.findById(acceptedFriendship.getId()).isEmpty());
    }

    @Test
    public void cancellingTheConfirmKeepsTheFriend(){
        browserHelper.visit("/friends");
        page.onceDialog(Dialog::dismiss);
        page.locator("#remove-friend-" + mario.getId()).click();
        assertThat(page.locator("#friend-" + mario.getId())).isVisible();
    }

    @Test
    public void cannotRemoveSomeoneElsesFriendship(){
        Friendship othersFriendship = new Friendship();
        othersFriendship.setUser(luigi);
        othersFriendship.setFriend(peach);
        othersFriendship.setAccepted(true);
        friendshipRepository.save(othersFriendship);

        assertThrows(SecurityException.class, () -> friendshipService.removeFriend(othersFriendship.getId(), currentUser.getId()));
    }
}