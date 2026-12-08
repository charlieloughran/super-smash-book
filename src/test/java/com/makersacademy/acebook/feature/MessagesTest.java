package com.makersacademy.acebook.feature;


import com.makersacademy.acebook.model.Message;
import com.makersacademy.acebook.model.User;
import com.makersacademy.acebook.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@ActiveProfiles("test")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class MessagesTest {

    @Autowired
    UserRepository userRepository;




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

        message = new Message()

    }


}
