package com.makersacademy.acebook.service;


import com.makersacademy.acebook.model.Message;
import com.makersacademy.acebook.model.User;
import com.makersacademy.acebook.repository.MessageRepository;
import com.makersacademy.acebook.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class MessageService {
    @Autowired
    UserRepository userRepository;

    @Autowired
    MessageRepository messageRepository;

    @Autowired
    NotificationService notificationService;


    @Transactional
    public Message sendMessage(Long sender_id, Long recipient_id, String content){

        if (sender_id.equals(recipient_id)){
            throw new IllegalArgumentException("you can't message yourself");
        }
        if (content == null || content.isBlank()){
            throw new IllegalArgumentException("Message is Empty");
        }
        String trimmed = content.trim();
        int countWords = trimmed.split("\\s+").length;
        if (countWords>30){
            throw new IllegalArgumentException("Maximum of 30 words");
        }
        if (trimmed.length()>300){
            throw new IllegalArgumentException("maximum of 300 characters");
        }

        //find users by their ids
        User sender = userRepository.getReferenceById(sender_id);
        User recipient = userRepository.getReferenceById(recipient_id);

        // construct message
        Message message = new Message(
                sender,
                recipient,
                trimmed
        );
        Message saved = messageRepository.save(message);
        notificationService.createChatNotification(recipient, sender);
        return saved;


    }
    @Transactional
    public List<Message> getConversation(Long currentUserId, Long otherUserId){
        return messageRepository.findBySenderIdAndRecipientIdOrRecipientIdAndSenderIdOrderByCreatedAtAsc(
                currentUserId,otherUserId,currentUserId,otherUserId
        );
    }

    // One entry per chat: the newest message between the user and each person they've messaged.
    // Messages come back newest first, so the first one we see for each person is their latest,
    // and the LinkedHashMap keeps the chats in that newest-first order.
    @Transactional
    public List<Message> getLatestMessagePerChat(Long currentUserId){
        List<Message> allMessages = messageRepository.findBySenderIdOrRecipientIdOrderByCreatedAtDesc(currentUserId, currentUserId);

        Map<Long, Message> latestByOtherUser = new LinkedHashMap<>();
        for (Message message : allMessages){
            boolean iSentIt = message.getSender().getId().equals(currentUserId);
            Long otherUserId = iSentIt ? message.getRecipient().getId() : message.getSender().getId();
            latestByOtherUser.putIfAbsent(otherUserId, message);
        }
        return new ArrayList<>(latestByOtherUser.values());
    }

}
