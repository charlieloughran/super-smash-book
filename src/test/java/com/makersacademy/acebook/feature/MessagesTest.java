package com.makersacademy.acebook.feature;


import com.makersacademy.acebook.model.Message;
import com.makersacademy.acebook.model.User;
import com.makersacademy.acebook.repository.MessageRepository;
import com.makersacademy.acebook.repository.UserRepository;
import com.makersacademy.acebook.service.MessageService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.Optional;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

@ActiveProfiles("test")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class MessagesTest {

    @Autowired
    UserRepository userRepository;

    @Autowired
    MessageService messageService;

    @Autowired
    MessageRepository messageRepository;



    private User recipient;
    private User sender;
    private Message message;

    @BeforeEach
    public void setUp(){
        recipient = new User();
        recipient.setUsername("Jon");

        userRepository.save(recipient);

        sender = new User();
        Long sender_id = sender.getId();
        sender.setUsername("Charlie");
        userRepository.save(sender);


    }
    @AfterEach
    public void tearDown() {
        messageRepository.deleteAll();
        userRepository.deleteAll();
    }

    //User can send a message
    @Test
    public void UserCanSendMessage(){
        messageService.sendMessage(sender.getId(),recipient.getId(),"hello");
        Optional<Message> message = messageRepository.findByContent("hello");
        assertThat(message).isPresent();
    }


}
