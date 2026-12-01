package com.makersacademy.acebook.repository;

import com.makersacademy.acebook.model.Like;
import com.makersacademy.acebook.model.Post;
import com.makersacademy.acebook.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface LikeRepository extends JpaRepository <Like, Long> {
    Optional<Like> findByPostAndUser(Post post, User user);
    long countByPost(Post post);


    List<Like> findAllByPostId(Long post_id);
}
