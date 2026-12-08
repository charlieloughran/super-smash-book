package com.makersacademy.acebook.config;

import java.nio.file.Path;
import java.nio.file.Paths;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {


    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // Register the folder where uploaded photos are stored.
        exposeDirectory("user-photos", registry);
        exposeDirectory("profile-photos", registry);

    }

    private void exposeDirectory(String dirName, ResourceHandlerRegistry registry) {
        Path uploadDir = Paths.get(dirName);
        // Get the full path to the folder on your local machine.
        String uploadPath = uploadDir.toFile().getAbsolutePath();
        // If the folder is "../user-photos", use "user-photos" in the browser URL.
        // uploadPath already points to the actual folder on disk.
        if (dirName.startsWith("../")) dirName = dirName.replace("../", "");

        // The ** matches the path after /user-photos/, including the user's
        // folder and the filename, as in /user-photos/42/photo.jpg.
        registry.addResourceHandler("/" + dirName + "/**")
                .addResourceLocations("file:" + uploadPath + "/");
    }
}
