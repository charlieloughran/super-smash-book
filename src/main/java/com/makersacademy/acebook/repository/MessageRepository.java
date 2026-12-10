package com.makersacademy.acebook.repository;

import com.makersacademy.acebook.model.Message;
import org.springframework.data.repository.CrudRepository;

import java.util.List;
import java.util.Optional;

public interface MessageRepository extends CrudRepository <Message, Long>{

    List<Message> findBySenderIdAndRecipientIdOrRecipientIdAndSenderIdOrderByCreatedAtAsc(Long currentUserId, Long otherUserId, Long currentUserId1, Long otherUserId1);

    Optional<Message> findByContent(String content);

    // Every message the user has sent or received, newest first (used to build the chats list)
    List<Message> findBySenderIdOrRecipientIdOrderByCreatedAtDesc(Long senderId, Long recipientId);
}
