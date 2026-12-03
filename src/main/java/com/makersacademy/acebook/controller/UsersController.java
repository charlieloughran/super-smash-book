package com.makersacademy.acebook.controller;

import com.makersacademy.acebook.model.User;
import com.makersacademy.acebook.repository.UserRepository;
import com.makersacademy.acebook.service.CurrentUserService;
import com.makersacademy.acebook.util.FileUploadUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.view.RedirectView;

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

@RestController
public class UsersController {
    private static final int MAX_AVATAR_DIMENSION = 512;


    @Autowired
    UserRepository userRepository;

    @Autowired
    CurrentUserService currentUserService;

    @GetMapping("/users/after-login")
    public RedirectView afterLogin() {
        //System.out.println("after login was called");
        currentUserService.getOrCreateCurrentUser();
        System.out.println(currentUserService.getCurrentUser());
        return new RedirectView("/users/profile");
    }

    @GetMapping("/users/profile") // Show the User their profile
    public ModelAndView showUserProfile() {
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
