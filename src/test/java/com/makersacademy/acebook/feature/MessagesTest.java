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


import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static java.beans.Beans.isInstanceOf;
import static org.assertj.core.api.Assertions.assertThat;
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
    @Test
    public void emptyMessageDenied(){
        assertThatThrownBy(() ->
                messageService.sendMessage(sender.getId(), recipient.getId(),"     "))
                .isInstanceOf(IllegalArgumentException.class);
    }
    @Test
    public void moreThan30WordsDenied(){
        String thirtyOneWords = "test ".repeat(31);
        assertThatThrownBy(() ->
                messageService.sendMessage(sender.getId(), recipient.getId(), thirtyOneWords))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Maximum of 30 words");
    }
    @Test
    public void MessageWith30WordsPass(){
        String thirtyWords = "test ".repeat(30);
        messageService.sendMessage(sender.getId(),recipient.getId(),thirtyWords);
        Optional<Message> message = messageRepository.findByContent(thirtyWords.trim()); // added .trim because it strips the spaces - D'oh
        assertThat(message).isPresent();
    }
    @Test
    public void morethan300CharactersDenied(){
        String Panic = "A".repeat(301);
        assertThatThrownBy(() ->
                 messageService.sendMessage(sender.getId(),recipient.getId(),Panic))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("maximum of 300 characters");
    }
    @Test
    public void messagesGoToRightPerson(){
        messageService.sendMessage(sender.getId(),recipient.getId(),"message for jon");
        messageService.sendMessage(sender.getId(), danish.getId() ,"message for danesh");

        List<Message> JonsMessages = messageService.getConversation(sender.getId(), recipient.getId());

        assertThat(JonsMessages).hasSize(1);
        assertThat(JonsMessages.get(0).getContent()).isEqualTo("message for jon");

    }
    @Test
    public void noChatsReturnsEmptyList(){
        List<Message> chats = messageService.getLatestMessagePerChat(sender.getId());
        assertThat(chats).isEmpty();
    }
    @Test
    public void oneChatPerPersonWithTheirLatestMessage(){
        messageService.sendMessage(sender.getId(), recipient.getId(), "first");
        messageService.sendMessage(recipient.getId(), sender.getId(), "second");
        messageService.sendMessage(sender.getId(), danish.getId(), "hi danesh");

        List<Message> chats = messageService.getLatestMessagePerChat(sender.getId());

        assertThat(chats).hasSize(2);
        assertThat(chats).extracting(Message::getContent).containsExactlyInAnyOrder("second", "hi danesh");
    }
    @Test
    public void receivedMessagesShowAsAChat(){
        messageService.sendMessage(sender.getId(), recipient.getId(), "hello jon");

        List<Message> JonsChats = messageService.getLatestMessagePerChat(recipient.getId());

        assertThat(JonsChats).hasSize(1);
        assertThat(JonsChats.get(0).getContent()).isEqualTo("hello jon");
    }
    @Test
    public void newestChatComesFirst(){
        Message older = new Message(sender, recipient, "older");
        older.setCreatedAt(LocalDateTime.now().minusHours(1));
        messageRepository.save(older);

        Message newer = new Message(sender, danish, "newer");
        newer.setCreatedAt(LocalDateTime.now());
        messageRepository.save(newer);

        List<Message> chats = messageService.getLatestMessagePerChat(sender.getId());

        assertThat(chats).extracting(Message::getContent).containsExactly("newer", "older");
    }
}
