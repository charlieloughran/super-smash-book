package com.makersacademy.acebook.config;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CloudinaryConfig {

    @Bean
    public Cloudinary cloudinary(@Value("${cloudinary.url}") String cloudinaryUrl) {
        Cloudinary cloudinary = new Cloudinary(cloudinaryUrl);
        if (cloudinary.config.cloudName == null) {
            throw new IllegalStateException(
                    "CLOUDINARY_URL did not parse. Does the cloud name contain an underscore?");
        }
        return cloudinary;
    }
}