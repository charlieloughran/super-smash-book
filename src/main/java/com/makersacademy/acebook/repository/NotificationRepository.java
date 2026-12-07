package com.makersacademy.acebook.repository;

import com.makersacademy.acebook.model.Like;
import com.makersacademy.acebook.model.Notification;
import com.makersacademy.acebook.model.Post;
import com.makersacademy.acebook.model.User;
import org.springframework.data.repository.CrudRepository;

import java.lang.reflect.Type;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface NotificationRepository extends CrudRepository <Notification, Long> {


    Optional<Notification> findByFriendshipId(Long id);

    Optional<Notification> findByLikeId(Long id);

    int countByRecipientAndInteractorAndPostAndNotificationType(User recipient, User interactor, Post post, String notificationType);

    boolean existsByRecipientAndInteractorAndPostAndNotificationType(User recipient, User interactor, Post post, String notificationType);

}