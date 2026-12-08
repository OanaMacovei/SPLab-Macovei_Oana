package org.example.proj.cookbook.config;

import org.example.proj.cookbook.ImageLoader;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;

import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URI;

@Configuration
public class WebConfig {

    @Bean
    public ImageLoader imageLoader() {
        return url -> {
            if (url.startsWith("http://") || url.startsWith("https://")) {
                return loadRemote(url);
            }
            try (InputStream in = new ClassPathResource("images/" + url).getInputStream()) {
                return in.readAllBytes();
            } catch (IOException e) {
                throw new IllegalArgumentException("Image not found: " + url);
            }
        };
    }

    private static byte[] loadRemote(String url) {
        try {
            HttpURLConnection connection = (HttpURLConnection) URI.create(url).toURL().openConnection();
            connection.setConnectTimeout(3000);
            connection.setReadTimeout(3000);
            connection.setRequestProperty("User-Agent", "cookbook-demo");
            try (InputStream in = connection.getInputStream()) {
                return in.readAllBytes();
            }
        } catch (IOException e) {
            throw new IllegalArgumentException("Image not found: " + url);
        }
    }
}
