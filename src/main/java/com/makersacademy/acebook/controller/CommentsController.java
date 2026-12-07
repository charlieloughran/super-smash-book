package com.makersacademy.acebook.controller;

import com.makersacademy.acebook.model.Comment;
import com.makersacademy.acebook.model.Post;
import com.makersacademy.acebook.model.User;
import com.makersacademy.acebook.repository.CommentRepository;
import com.makersacademy.acebook.repository.PostRepository;
import com.makersacademy.acebook.repository.UserRepository;
import com.makersacademy.acebook.service.CurrentUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.servlet.view.RedirectView;

@Controller
public class CommentsController {

    //comment repo is new, rest I've copied from PostController
    @Autowired
    CommentRepository commentRepository;
    @Autowired
    PostRepository postRepository;
    @Autowired
    UserRepository userRepository;
    @Autowired
    CurrentUserService currentUserService;

    //Runs when comment is sent, {postId} comes from URL
    @PostMapping("/posts/{postId}/comments")
    //Post being commented on
    public RedirectView create(@PathVariable Long postId,
                               //comment from form
                               @RequestParam String content,
                               //passes message through redirect
                               RedirectAttributes redirectAttributes){
        //error when comment is empty
        if (content == null || content.isBlank()){
            redirectAttributes.addFlashAttribute("commentError", "Comment can't be empty.");
            return new RedirectView("/posts");
        }

        //taken from PostsController, get the signed in users email
        User loggedInUser = currentUserService.getCurrentUser();
        //stole this from the Makers original postsrepository, changed logic a bit to reflect post rather than users.
        //basically checking if the post is missing, then throws an error if so
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new IllegalStateException("Operation failed - try again later"));

        //build the actual comment, link it to the post, user, submit.
        Comment comment = new Comment();
        comment.setContent(content.trim());
        comment.setPost(post);
        comment.setUser(loggedInUser);
        commentRepository.save(comment);

        return new RedirectView("/posts");
    }

    //edit comments
    @PostMapping("/comments/{commentId}/edit")
    public RedirectView edit(@PathVariable Long commentId,
                             @RequestParam String content,
                             RedirectAttributes redirectAttributes){
        Comment comment = findOwnComment(commentId);

        if (content == null || content.isBlank()){
            redirectAttributes.addFlashAttribute("commentError", "Comment can't be empty.");
            return new RedirectView("/posts");
        }
        comment.setContent(content.trim());
        comment.setEdited(true);
        commentRepository.save(comment);
        return new RedirectView("/posts");
    }

    //delete comments
    @PostMapping("/comments/{commentId}/delete")
    public RedirectView delete(@PathVariable Long commentId){
        Comment comment = findOwnComment(commentId);
        commentRepository.delete(comment);
        return new RedirectView("/posts");
    }

    // confirms comment belongs to logged in user
    private Comment findOwnComment(Long commentId){
        Comment comment = commentRepository.findById(commentId).orElseThrow(() -> new IllegalStateException("Operation failed - try again later"));
        User currentUser = currentUserService.getCurrentUser();
        if (comment.getUser() == null || !comment.getUser().getId().equals(currentUser.getId())){
            throw new IllegalStateException("You can only change your own comments.");
        }
        return comment;
    }
}
