package com.makersacademy.acebook.controller;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.makersacademy.acebook.model.Like;
import com.makersacademy.acebook.model.Post;
import com.makersacademy.acebook.model.User;
import com.makersacademy.acebook.repository.LikeRepository;
import com.makersacademy.acebook.repository.PostRepository;
import com.makersacademy.acebook.service.CurrentUserService;
import com.makersacademy.acebook.service.FriendshipService;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;

import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.view.RedirectView;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;


@Controller
public class PostsController {

    @Autowired
    PostRepository postRepository;

    @Autowired
    CurrentUserService currentUserService;

    @Autowired
    LikeRepository likeRepository;

    @Autowired
    FriendshipService friendshipService;

    @Autowired
    Cloudinary cloudinary;

    @GetMapping("/posts")
    public String index(@RequestParam(name = "open", required = false) Long openPostId,
                        @RequestParam(name = "filter", defaultValue = "everyone") String filter,
                        Model model) {
        User loggedInUser = currentUserService.getCurrentUser();
        boolean friendsOnly = filter.equals("friends");
        boolean hasFriends = true;
        List<Post> posts;

        if (friendsOnly) {
            //posts by friends view
            List<User> friends = friendshipService.getFriends(loggedInUser.getId());
            hasFriends = !friends.isEmpty();
            List<User> authors = new ArrayList<>(friends);
            authors.add(loggedInUser);
            posts = postRepository.findByUserInOrderByCreatedAtDesc(authors);
        } else {
            //posts by everyone
            posts = postRepository.findAllByOrderByCreatedAtDesc();
        }
        for (Post post : posts){
            List<Like> likesPerPost = likeRepository.findAllByPostId(post.getId());
            post.setLikes(likesPerPost);

        }
        model.addAttribute("posts", posts);
        model.addAttribute("post", new Post());
//        added the logged-in users username, needed to make it clickable
        model.addAttribute("currentUsername", currentUserService.getCurrentUsername());
        model.addAttribute("currentUserId", loggedInUser.getId());
        model.addAttribute("openPostId", openPostId);
        model.addAttribute("filter", friendsOnly ? "friends" : "everyone");
        model.addAttribute("hasFriends", hasFriends);

        return "posts/index";
    }

    @PostMapping("/posts/upload")
    public RedirectView create(@ModelAttribute Post post,
                               @RequestParam("imageFile") MultipartFile multipartFile,
                               RedirectAttributes redirectAttributes) {

        User loggedInUser = currentUserService.getCurrentUser();
        post.setUser(loggedInUser);

        // Only upload media if the user added a file.
        if (!multipartFile.isEmpty()) {
            String contentType = multipartFile.getContentType();
            boolean isVideo = contentType != null && contentType.startsWith("video/");

            try {
                Map result = cloudinary.uploader().upload(
                        multipartFile.getBytes(),
                        ObjectUtils.asMap(
                                "folder", (isVideo ? "user-videos/" : "user-photos/") + loggedInUser.getId(),
                                "resource_type", isVideo ? "video" : "image",
                                "allowed_formats", isVideo ? "mp4,webm,mov" : "jpg,png,webp,gif"));

                String url = (String) result.get("secure_url");
                if (isVideo) {
                    post.setVideo(url);
                } else {
                    post.setImage(url);
                }
            } catch (IOException | RuntimeException e) {
                redirectAttributes.addFlashAttribute("postError", "Upload failed. Check the file type and size, then try again.");
                return new RedirectView("/posts/upload");
            }
        }

        postRepository.save(post);
        return new RedirectView("/posts");
    }

    @PostMapping("/posts")
    public RedirectView create(@ModelAttribute Post post, RedirectAttributes redirectAttributes) {
        if (post == null || post.getContent().isBlank()){
            redirectAttributes.addFlashAttribute("postError", "Post can't be empty.");
            return new RedirectView("/posts");
        }
        User loggedInUser = currentUserService.getCurrentUser();

        post.setUser(loggedInUser);
        postRepository.save(post);
        return new RedirectView("/posts");
    }

    @GetMapping("/posts/upload") // Add a new post on its own page
    public ModelAndView createPost () {
        ModelAndView newPost = new ModelAndView("/posts/new");
        Iterable<Post> posts = postRepository.findAll();
        newPost.addObject("posts", posts);
        newPost.addObject("post", new Post());
        return newPost;
    }

    @GetMapping("/posts/show") // Shows post details Likes and Comments
    public ModelAndView showPostDetails () {
        return new ModelAndView("/posts/show");
    }

    @PostMapping("/posts/{id}/delete")
    public RedirectView delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        User loggedInUser = currentUserService.getCurrentUser();

        Post post = postRepository.findById(id).orElse(null);
        if (post == null) {
            redirectAttributes.addFlashAttribute("postError", "Post not found.");
            return new RedirectView("/posts");
        }

        if (post.getUser() == null || !post.getUser().getId().equals(loggedInUser.getId())) {
            redirectAttributes.addFlashAttribute("postError", "You can only delete your own posts.");
            return new RedirectView("/posts");
        }

        post.getLikes().clear();
        post.getComments().clear();
        postRepository.delete(post);
        redirectAttributes.addFlashAttribute("postSuccess", "Post deleted.");
        return new RedirectView("/posts");
    }

    @GetMapping("/posts/{id}/edit")
    public String editForm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        User loggedInUser = currentUserService.getCurrentUser();
        Post post = postRepository.findById(id).orElse(null);

        if (post == null) {
            redirectAttributes.addFlashAttribute("postError", "Post not found.");
            return "redirect:/posts";
        }

        if (post.getUser() == null || !post.getUser().getId().equals(loggedInUser.getId())) {
            redirectAttributes.addFlashAttribute("postError", "You can only edit your own posts.");
            return "redirect:/posts";
        }

        model.addAttribute("post", post);
        model.addAttribute("currentUsername", currentUserService.getCurrentUsername());
        model.addAttribute("currentUserId", loggedInUser.getId());
        return "posts/edit";
    }

    @PostMapping("/posts/{id}/edit")
    public RedirectView update(@PathVariable Long id,
                               @RequestParam("content") String content,
                               RedirectAttributes redirectAttributes) {
        User loggedInUser = currentUserService.getCurrentUser();
        Post post = postRepository.findById(id).orElse(null);

        if (post == null) {
            redirectAttributes.addFlashAttribute("postError", "Post not found.");
            return new RedirectView("/posts");
        }

        if (post.getUser() == null || !post.getUser().getId().equals(loggedInUser.getId())) {
            redirectAttributes.addFlashAttribute("postError", "You can only edit your own posts.");
            return new RedirectView("/posts");
        }

        if (content == null || content.isBlank()) {
            redirectAttributes.addFlashAttribute("postError", "Post can't be empty.");
            return new RedirectView("/posts/" + id + "/edit");
        }

        post.setContent(content.trim());
        post.setEdited(true);
        // Intentionally leave post.createdAt untouched so the original timestamp stays intact
        postRepository.save(post);

        redirectAttributes.addFlashAttribute("postSuccess", "Post updated.");
        return new RedirectView("/posts");
    }

}
