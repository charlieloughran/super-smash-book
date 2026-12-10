package com.makersacademy.acebook.controller;


import com.makersacademy.acebook.model.Message;
import com.makersacademy.acebook.model.User;
import com.makersacademy.acebook.repository.UserRepository;
import com.makersacademy.acebook.service.CurrentUserService;
import com.makersacademy.acebook.service.FriendshipService;
import com.makersacademy.acebook.service.MessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.servlet.view.RedirectView;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Controller
public class MessagesController {

    @Autowired
    MessageService messageService;

    @Autowired
    UserRepository userRepository;

    @Autowired
    CurrentUserService currentUserService;

    @Autowired
    FriendshipService friendshipService;

    @GetMapping("/messages")
    public ModelAndView index(){
        User me = currentUserService.getOrCreateCurrentUser();
        List<Message> chats = messageService.getLatestMessagePerChat(me.getId());
        List<User> friends = friendshipService.getFriends(me.getId());

        List<Long> chatUserIds = new ArrayList<>();
        for (Message chat : chats){
            boolean currentUserSentIt = chat.getSender().getId().equals(me.getId());
            chatUserIds.add(currentUserSentIt ? chat.getRecipient().getId() : chat.getSender().getId());
        }

        List<User> friendsToChatWith = new ArrayList<>();
        for (User friend : friends){
            if (!chatUserIds.contains(friend.getId())){
                friendsToChatWith.add(friend);
            }
        }

        ModelAndView messagesPage = new ModelAndView("messages/index");
        messagesPage.addObject("me", me);
        messagesPage.addObject("chats", chats);
        messagesPage.addObject("friends", friends);
        messagesPage.addObject("friendsToChatWith", friendsToChatWith);
        return messagesPage;
    }

    @GetMapping("/messages/{otherUserId}")
    public ModelAndView conversation(@PathVariable Long otherUserId){
        Optional<User> otherUser = userRepository.findById(otherUserId);
        if (otherUser.isEmpty()){
            ModelAndView notfound = new ModelAndView("users/not-found");
        }
        // use logged in use to set 'me' and put that with 'otherUser' to find conversation
        User me = currentUserService.getCurrentUser();
        List<Message> messages = messageService.getConversation(me.getId(),otherUserId);

        ModelAndView conversationPage = new ModelAndView("messages/conversation");
        conversationPage.addObject("me",me);
        conversationPage.addObject("otherUser",otherUser.get());
        conversationPage.addObject("messages",messages);
        return conversationPage;
    }

    @PostMapping("messages/{otherUserId}")
    public RedirectView send (@PathVariable Long otherUserId,
                              @RequestParam String content,
                              RedirectAttributes redirectAttributes){
        User me = currentUserService.getCurrentUser();
        try {
            messageService.sendMessage(me.getId(),otherUserId,content);
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("messageError", e.getMessage());
        }
        return new RedirectView("/messages/" + otherUserId);
    }
    }
