package com.makersacademy.acebook.controller;

import com.makersacademy.acebook.service.CommentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.servlet.view.RedirectView;

@Controller
public class CommentsController {

    @Autowired
    private CommentService commentService;

    @PostMapping("/posts/{postId}/comments")
    public RedirectView create(@PathVariable Long postId,
                               @RequestParam String content,
                               RedirectAttributes redirectAttributes) {
        try {
            commentService.createComment(postId, content);
        } catch (IllegalArgumentException | IllegalStateException e) {
            redirectAttributes.addFlashAttribute("commentError", e.getMessage());
        }
        return new RedirectView("/posts");
    }

    @PostMapping("/comments/{commentId}/edit")
    public RedirectView edit(@PathVariable Long commentId,
                             @RequestParam String content,
                             RedirectAttributes redirectAttributes) {
        try {
            commentService.updateComment(commentId, content);
        } catch (IllegalArgumentException | IllegalStateException e) {
            redirectAttributes.addFlashAttribute("commentError", e.getMessage());
        }
        return new RedirectView("/posts");
    }

    @PostMapping("/comments/{commentId}/delete")
    public RedirectView delete(@PathVariable Long commentId,
                               RedirectAttributes redirectAttributes) {
        try {
            commentService.deleteComment(commentId);
        } catch (IllegalStateException e) {
            redirectAttributes.addFlashAttribute("commentError", e.getMessage());
        }
        return new RedirectView("/posts");
    }
}