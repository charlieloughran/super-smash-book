package com.makersacademy.acebook.service;

import com.makersacademy.acebook.model.Comment;
import com.makersacademy.acebook.model.Post;
import com.makersacademy.acebook.model.User;
import com.makersacademy.acebook.repository.CommentRepository;
import com.makersacademy.acebook.repository.PostRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class CommentService {

    @Autowired
    private CommentRepository commentRepository;

    @Autowired
    private PostRepository postRepository;

    @Autowired
    private CurrentUserService currentUserService;

    public void createComment(Long postId, String content) {
        if (content == null || content.isBlank()) {
            throw new IllegalArgumentException("Comment can't be empty.");
        }

        User loggedInUser = currentUserService.getCurrentUser();
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new IllegalStateException("Operation failed - try again later"));

        Comment comment = new Comment();
        comment.setContent(content.trim());
        comment.setPost(post);
        comment.setUser(loggedInUser);
        commentRepository.save(comment);
    }

    public void updateComment(Long commentId, String content) {
        if (content == null || content.isBlank()) {
            throw new IllegalArgumentException("Comment can't be empty.");
        }

        Comment comment = findOwnComment(commentId);
        comment.setContent(content.trim());
        comment.setEdited(true);
        commentRepository.save(comment);
    }

    public void deleteComment(Long commentId) {
        Comment comment = findOwnComment(commentId);
        commentRepository.delete(comment);
    }

    public Comment findOwnComment(Long commentId) {
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new IllegalStateException("Operation failed - try again later"));
        User currentUser = currentUserService.getCurrentUser();

        if (comment.getUser() == null || !comment.getUser().getId().equals(currentUser.getId())) {
            throw new IllegalStateException("You can only change your own comments.");
        }
        return comment;
    }
}