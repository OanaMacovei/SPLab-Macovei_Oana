package org.example.proj.cookbook.controllers;

import org.example.proj.cookbook.service.CookbookService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.Map;

import static org.springframework.http.ResponseEntity.created;

@RestController
@RequestMapping("/api/components")
public class ComponentController {
    private CookbookService service;

    public ComponentController(CookbookService service) {
        this.service = service;
    }

    @PostMapping("/{id}/ingredients")
    public ResponseEntity<Map<String, Object>> addIngredient(@PathVariable Long id, @RequestParam String name, @RequestParam double grams) {
        return created(service.addIngredient(id, name, grams));
    }

    @PostMapping("/{id}/photos")
    public ResponseEntity<Map<String, Object>> addPhoto(@PathVariable Long id, @RequestParam String name, @RequestParam String imageUrl, @RequestParam String caption) {
        return created(service.addPhoto(id, name, imageUrl, caption));
    }

    @PostMapping("/{id}/instructions")
    public ResponseEntity<Map<String, Object>> addInstruction(@PathVariable Long id, @RequestParam String name,@RequestParam String text, @RequestParam int orderIndex) {
        return created(service.addInstruction(id, name, text, orderIndex));
    }

    @PostMapping("/{id}/timers")
    public ResponseEntity<Map<String, Object>> addTimer(@PathVariable Long id, @RequestParam String name, @RequestParam int seconds, @RequestParam String label) {
        return created(service.addTimer(id, name, seconds, label));
    }

    private static ResponseEntity<Map<String, Object>> created(Long nodeId) {
        return ResponseEntity.created(URI.create("/api/nodes/" + nodeId)).body(Map.of("id", nodeId));
    }
}
