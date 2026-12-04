package com.makersacademy.acebook.repository;

import com.makersacademy.acebook.model.Notification;
import com.makersacademy.acebook.model.User;
import org.springframework.data.repository.CrudRepository;

import java.lang.reflect.Type;
import java.util.List;
import java.util.Optional;

public interface NotificationRepository extends CrudRepository <Notification, Long> {


    Optional<Notification> findByFriendshipId(Long id);

    Optional<Notification> findByLikeId(Long id);
}