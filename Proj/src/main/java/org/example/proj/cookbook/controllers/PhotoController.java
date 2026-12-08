package org.example.proj.cookbook.controllers;

import org.example.proj.cookbook.ImageLoader;
import org.example.proj.cookbook.ProxyPhoto;
import org.example.proj.cookbook.RealPhoto;
import org.example.proj.cookbook.models.Photo;
import org.example.proj.cookbook.repository.PhotoRepository;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;

@RestController
@RequestMapping("/api/photos")
public class PhotoController {

    private static final MediaType SVG = MediaType.valueOf("image/svg+xml");

    private final PhotoRepository photos;
    private final ImageLoader imageLoader;

    public PhotoController(PhotoRepository photos, ImageLoader imageLoader) {
        this.photos = photos;
        this.imageLoader = imageLoader;
    }

    @GetMapping("/{id}")
    public ResponseEntity<byte[]> image(@PathVariable Long id) {
        Photo photo = photos.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("No photo with id " + id));

        ProxyPhoto view = new ProxyPhoto(new RealPhoto(photo, imageLoader));
        try {
            return ResponseEntity.ok()
                    .contentType(mediaType(view.getImageUrl()))
                    .body(view.loadImage());
        } catch (IllegalArgumentException missing) {
            return ResponseEntity.ok().contentType(SVG).body(placeholder(photo));
        }
    }

    private static MediaType mediaType(String url) {
        String lower = url == null ? "" : url.toLowerCase();
        if (lower.endsWith(".svg")) {
            return SVG;
        }
        if (lower.endsWith(".png")) {
            return MediaType.IMAGE_PNG;
        }
        if (lower.endsWith(".gif")) {
            return MediaType.IMAGE_GIF;
        }
        if (lower.endsWith(".webp")) {
            return MediaType.valueOf("image/webp");
        }
        return MediaType.IMAGE_JPEG;
    }

    private static byte[] placeholder(Photo photo) {
        String name = escape(photo.getName());
        String caption = escape(photo.getCaption() == null ? photo.getImageUrl() : photo.getCaption());
        String svg = """
                <svg xmlns="http://www.w3.org/2000/svg" width="320" height="200" viewBox="0 0 320 200">
                  <rect width="320" height="200" fill="#f3e2d8"/>
                  <circle cx="160" cy="74" r="30" fill="#b4552d" opacity="0.85"/>
                  <circle cx="160" cy="74" r="12" fill="#f3e2d8" opacity="0.9"/>
                  <text x="160" y="136" text-anchor="middle" font-family="Segoe UI, sans-serif" font-size="16" fill="#2b2b2b">%s</text>
                  <text x="160" y="160" text-anchor="middle" font-family="Segoe UI, sans-serif" font-size="12" fill="#7a7368">%s</text>
                </svg>
                """.formatted(name, caption);
        return svg.getBytes(StandardCharsets.UTF_8);
    }

    private static String escape(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }
}
