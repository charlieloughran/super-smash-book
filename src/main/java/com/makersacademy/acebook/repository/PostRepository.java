package com.makersacademy.acebook.repository;

import com.makersacademy.acebook.model.Post;
import com.makersacademy.acebook.model.User;
import org.springframework.data.repository.CrudRepository;

import java.util.List;

public interface PostRepository extends CrudRepository<Post, Long> {
    public List<Post> findAllByOrderByCreatedAtDesc();
    public List<Post> findByUserOrderByCreatedAtDesc(User user);
    public List<Post> findByUserInOrderByCreatedAtDesc(List<User> users);
}
