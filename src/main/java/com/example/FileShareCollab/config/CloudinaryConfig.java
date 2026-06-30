package com.example.FileShareCollab.config;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CloudinaryConfig {

    @Value("${CLOUD_NAME}")
    private String cloud_name;

    @Value("${API_KEY}")
    private String api_key;

    @Value("${SECRET_KEY}")
    private String secret_key;

    @Bean
    public Cloudinary cloudinary() {
        return new Cloudinary(
                ObjectUtils.asMap(
                        "cloud_name", cloud_name,
                        "api_key", api_key,
                        "api_secret", secret_key
                )
        );
    }
}
