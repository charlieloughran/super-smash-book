package com.makersacademy.acebook.controller;

import com.makersacademy.acebook.model.Friendship;
import com.makersacademy.acebook.model.Post;
import com.makersacademy.acebook.model.User;
import com.makersacademy.acebook.service.CurrentUserService;
import com.makersacademy.acebook.service.FriendshipService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.view.RedirectView;

import java.util.List;

@Controller
public class FriendsController {

    @Autowired
    FriendshipService friendshipService;
    @Autowired
    CurrentUserService currentUserService;


    @GetMapping("/friends") // Shows post details Likes and Comments
    public ModelAndView showFriendsList () {
            Long userId = currentUserService.getOrCreateCurrentUser().getId();
            List<User> friends = friendshipService.getFriends(userId);
            List<Friendship> outgoingRequests = friendshipService.getOutgoingPendingRequests(userId);

            ModelAndView modelAndView = new ModelAndView("friends/index");
            modelAndView.addObject("friends", friends);
            modelAndView.addObject("outgoingRequests", outgoingRequests);
            modelAndView.addObject("friendshipIds", friendshipService.getFriendshipIdsByFriend(userId));
            return modelAndView;
        }




    @GetMapping("/friends/requests") // Shows post details Likes and Comments
    public ModelAndView showFriendRequests () {
        Long userId = currentUserService.getOrCreateCurrentUser().getId();
        List<Friendship> incomingRequests = friendshipService.getIncomingPendingRequests(userId);


        ModelAndView modelAndView = new ModelAndView("friends/requests");
        modelAndView.addObject("incomingRequests", incomingRequests);


        return modelAndView;
    }

    @PostMapping("/friends/{friendshipId}/cancel")
    public RedirectView cancelOutgoingRequest(@PathVariable long friendshipId) {
        friendshipService.cancelFriendRequest(friendshipId, currentUserService.getCurrentUser().getId());
        return new RedirectView("/friends");
    }


    @PostMapping("/friends/{friendshipId}/confirm")
    public RedirectView confirmRequest(@PathVariable long friendshipId) {
        friendshipService.acceptFriendRequest(friendshipId, currentUserService.getCurrentUser().getId());
        return new RedirectView("/friends");
    }

    @PostMapping("/friends/{friendshipId}/deny")
    public RedirectView denyRequest(@PathVariable long friendshipId) {
        friendshipService.declineFriendRequest(friendshipId, currentUserService.getCurrentUser().getId());
        return new RedirectView("/friends");
    }

    @PostMapping("/friends/{friendshipId}/remove")
    public RedirectView removeFriend(@PathVariable long friendshipId){
        friendshipService.removeFriend(friendshipId, currentUserService.getCurrentUser().getId());
        return new RedirectView("/friends");
    }

}


