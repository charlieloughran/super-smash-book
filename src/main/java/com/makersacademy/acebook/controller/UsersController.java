package com.makersacademy.acebook.controller;

import com.makersacademy.acebook.model.Post;
import com.makersacademy.acebook.model.User;
import com.makersacademy.acebook.repository.LikeRepository;
import com.makersacademy.acebook.repository.PostRepository;
import com.makersacademy.acebook.repository.UserRepository;
import com.makersacademy.acebook.service.CurrentUserService;
<<<<<<< HEAD
import com.makersacademy.acebook.util.FileUploadUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.multipart.MultipartFile;
=======
import com.makersacademy.acebook.service.FriendshipService;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.HashMap;
>>>>>>> aa0bc7ae6fff218512b235b7978d955ddba9eadb
import java.util.List;
import java.util.Optional;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.servlet.view.RedirectView;

<<<<<<< HEAD
import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Iterator;
import java.util.Locale;
=======
import java.sql.SQLOutput;
import java.util.Map;
>>>>>>> aa0bc7ae6fff218512b235b7978d955ddba9eadb

@RestController
public class UsersController {
    private static final int MAX_AVATAR_DIMENSION = 512;


    @Autowired
    UserRepository userRepository;

    @Autowired
    CurrentUserService currentUserService;
    @Autowired
    private PostRepository postRepository;
    @Autowired
    FriendshipService friendshipService;

    @GetMapping("/users/after-login")
    public RedirectView afterLogin() {
        //System.out.println("after login was called");
        currentUserService.getOrCreateCurrentUser();
        System.out.println(currentUserService.getCurrentUser());
        return new RedirectView("/users/profile");
    }

    @GetMapping("/users/{id}")
    public ModelAndView showUserById(@PathVariable Long id) {
        Optional<User> userOptional = userRepository.findById(id);

        if (userOptional.isEmpty()) {
            ModelAndView notFoundView = new ModelAndView("users/not-found");
            notFoundView.setStatus(HttpStatus.NOT_FOUND);
            return notFoundView;
        }

        User profileUser = userOptional.get();
        User currentUser = currentUserService.getOrCreateCurrentUser();
        boolean isOwnProfile = currentUser.getId().equals(profileUser.getId());
        List<Post> posts = postRepository.findByUserOrderByCreatedAtDesc(profileUser);

        boolean areFriends = false;
        boolean hasPendingRequest = false;

        if (!isOwnProfile) {
            //sets areFriends bool to true if you are friends already
            areFriends = friendshipService.getFriends(currentUser.getId()).stream()
                    .anyMatch(friend -> friend.getId().equals(profileUser.getId()));
            //if areFriendsBool remains false, check to see if there is an ongoing request
            //and changes hasPendingRequest bool to treu
            if (!areFriends) {
                hasPendingRequest = friendshipService.getOutgoingPendingRequests(currentUser.getId()).stream()
                        .anyMatch(request -> request.getFriend().getId().equals(profileUser.getId()));
            }
        }
        ModelAndView modelAndView = new ModelAndView("users/show");
        modelAndView.addObject("profileUser", profileUser);
        modelAndView.addObject("isOwnProfile", isOwnProfile);
        modelAndView.addObject("areFriends", areFriends);
        modelAndView.addObject("hasPendingRequest",hasPendingRequest);
        modelAndView.addObject("posts", posts);
        return modelAndView;
    }

    @PostMapping("/users/{id}/friend-requests")
    public RedirectView sendFriendRequest(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        if (userRepository.findById(id).isEmpty()) {
            return new RedirectView("users/not-found");
        }

        User currentUser = currentUserService.getOrCreateCurrentUser();

        try {
            friendshipService.sendFriendRequest(currentUser.getId(), id);
            redirectAttributes.addFlashAttribute("friendNotice", "Friend request sent.");
        } catch (IllegalStateException | IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("friendError", ex.getMessage());
        }

        return new RedirectView("/users/{id}");
    }



    @GetMapping("/users/profile") // Show the User their profile
    public ModelAndView showUserProfile() {
<<<<<<< HEAD
        ModelAndView modelAndView = new ModelAndView("users/profile");
        modelAndView.addObject("user", currentUserService.getCurrentUser());
        return modelAndView;
    }

    @PostMapping("/users/profile/avatar")
    public RedirectView uploadAvatar(@RequestParam("avatar") MultipartFile avatar) throws IOException {
        if (avatar.isEmpty()) {
            return new RedirectView("/users/profile?avatarError");
        }

        String extension;
        byte[] imageContent;
        try {
            extension = supportedImageExtension(avatar);
            if (extension == null) {
                return new RedirectView("/users/profile?avatarError");
            }
            imageContent = resizeImage(avatar, extension);
        } catch (IOException exception) {
            return new RedirectView("/users/profile?avatarError");
        }

        User user = currentUserService.getCurrentUser();
        String uploadDirectory = "user-photos/" + user.getId();
        String fileName = "avatar." + extension;
        FileUploadUtil.saveFile(uploadDirectory, fileName, imageContent);

        user.setImage_url(uploadDirectory + "/" + fileName);
        userRepository.save(user);
        return new RedirectView("/users/profile?avatarUpdated");
    }

    private String supportedImageExtension(MultipartFile image) throws IOException {
        try (InputStream input = image.getInputStream();
             ImageInputStream imageInput = ImageIO.createImageInputStream(input)) {
            if (imageInput == null) {
                return null;
            }

            Iterator<ImageReader> readers = ImageIO.getImageReaders(imageInput);
            if (!readers.hasNext()) {
                return null;
            }

            ImageReader reader = readers.next();
            try {
                reader.setInput(imageInput);
                String format = reader.getFormatName().toLowerCase(Locale.ROOT);
                if (reader.read(0) == null) {
                    return null;
                }
                return switch (format) {
                    case "jpg", "jpeg" -> "jpg";
                    case "png" -> "png";
                    case "gif" -> "gif";
                    default -> null;
                };
            } finally {
                reader.dispose();
            }
        }
    }

    private byte[] resizeImage(MultipartFile image, String format) throws IOException {
        BufferedImage original;
        try (InputStream input = image.getInputStream()) {
            original = ImageIO.read(input);
        }
        if (original == null) {
            throw new IOException("Could not read uploaded image");
        }

        int largestDimension = Math.max(original.getWidth(), original.getHeight());
        if (largestDimension <= MAX_AVATAR_DIMENSION) {
            return image.getBytes();
        }

        double scale = (double) MAX_AVATAR_DIMENSION / largestDimension;
        int width = Math.max(1, (int) Math.round(original.getWidth() * scale));
        int height = Math.max(1, (int) Math.round(original.getHeight() * scale));
        int imageType = original.getColorModel().hasAlpha()
                ? BufferedImage.TYPE_INT_ARGB
                : BufferedImage.TYPE_INT_RGB;
        BufferedImage resized = new BufferedImage(width, height, imageType);
        Graphics2D graphics = resized.createGraphics();
        try {
            graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            graphics.setRenderingHint(RenderingHints.KEY_RENDERING,
                    RenderingHints.VALUE_RENDER_QUALITY);
            graphics.drawImage(original, 0, 0, width, height, null);
        } finally {
            graphics.dispose();
        }

        try (ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            if (!ImageIO.write(resized, format, output)) {
                throw new IOException("Could not resize uploaded image");
            }
            return output.toByteArray();
        }
=======
        User currentUser = currentUserService.getCurrentUser();
        List<Post> posts = postRepository.findByUserOrderByCreatedAtDesc(currentUser);

        ModelAndView myPage = new ModelAndView("/users/profile");
        myPage.addObject("user", currentUser);
        myPage.addObject("posts", posts);
        return myPage;
    }

    // Runs when bio form on profile is submitted
    @PostMapping("/users/profile/bio")
    public RedirectView updateBio(@RequestParam String bio, RedirectAttributes redirectAttributes){
        String trimmedBio = bio.trim();
        //rejects if bio is too long
        if (trimmedBio.length() > 300){
            redirectAttributes.addFlashAttribute("bioError", "Bio can't be longer than 300 characters.");
            return new RedirectView("/users/profile");
        }

        //Saves bio, empty box deletes
        User currentUser = currentUserService.getCurrentUser();
        currentUser.setBio(trimmedBio.isEmpty() ? null : trimmedBio);
        userRepository.save(currentUser);
        return new RedirectView(("/users/profile"));
>>>>>>> aa0bc7ae6fff218512b235b7978d955ddba9eadb
    }

    @GetMapping("/users/show") // Show friends profile
    public ModelAndView showFriendProfile() {
        return new ModelAndView("/users/show");
    }

    @GetMapping("/users/posts") // Show users posts
    public ModelAndView showUserPosts() {
        return new ModelAndView("/users/posts");
    }

    @GetMapping("/users/posts/photos") // Show users posts
    public ModelAndView showUserPostPhotos() {
        return new ModelAndView("/users/photos");
    }

    @GetMapping("/users/search")
    public ModelAndView searchUsers(@RequestParam(name = "query", defaultValue = "") String query) {
        List<User> users = userRepository.findByNameContainingIgnoreCaseOrUsernameContainingIgnoreCase(query, query);

        ModelAndView modelAndView = new ModelAndView("users/search");
        modelAndView.addObject("query", query);
        modelAndView.addObject("users", users);
        return modelAndView;
    }
}
