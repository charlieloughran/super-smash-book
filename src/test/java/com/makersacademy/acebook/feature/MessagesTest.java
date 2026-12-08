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

import static java.beans.Beans.isInstanceOf;
import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;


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
    private User danish;
    private Message message;

    @BeforeEach
    public void setUp(){
        recipient = new User();
        recipient.setUsername("Jon");
        userRepository.save(recipient);

        sender = new User();
        sender.setUsername("Charlie");
        userRepository.save(sender);

        danish = new User();
        danish.setUsername("Danesh");
        userRepository.save(danish);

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
    @Test
    public void MessageTrimmedSuccesfully(){
        messageService.sendMessage(sender.getId(),recipient.getId(),"    hello   ");
        assertThat( messageRepository.findByContent("hello"));
    }
    @Test
    public void UserCannotMessageThemselves(){
        assertThatThrownBy(() ->
                messageService.sendMessage(sender.getId(), sender.getId(), "remind myself to get milk"))
                        .isInstanceOf(IllegalArgumentException.class)
                        .hasMessage("you can't message yourself");
}
}
