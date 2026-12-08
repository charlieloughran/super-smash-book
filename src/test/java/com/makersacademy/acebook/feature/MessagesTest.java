package com.makersacademy.acebook.feature;


import com.makersacademy.acebook.model.Message;
import com.makersacademy.acebook.model.User;
import com.makersacademy.acebook.repository.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

@ActiveProfiles("test")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class MessagesTest {

    @Autowired
    UserRepository userRepository;

    @Autowired
    MessageService messageService;




    private User recipient;
    private User sender;
    private Message message;

    @BeforeEach
    public void setUp(){
        recipient = new User();
        recipient.setUsername("Jon");
        userRepository.save(recipient);

        sender = new User();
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
        message = new Message(sender,recipient,"Hello");
        messageRepository.save(message);
        messageService.sendMessage(message);
        messageService.createMessage(recipient)
        assertThat(message).isPresent();

    }


}
