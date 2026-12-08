package org.example.proj.cookbook.controllers;

import org.example.proj.cookbook.ImageLoader;
import org.example.proj.cookbook.RecipeSummary;
import org.example.proj.cookbook.service.CookbookService;
import org.example.proj.cookbook.view.RecipeView;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.Map;

@RestController
@RequestMapping("/api/recipes")
public class RecipeController {
    private CookbookService service;
    private ImageLoader imageLoader;

    public RecipeController(CookbookService service, ImageLoader imageLoader) {
        this.service = service;
        this.imageLoader = imageLoader;
    }

    @GetMapping("/{id}/summary")
    public RecipeSummary summary(@PathVariable Long id, @RequestParam(defaultValue = "2") int portions) {
        return service.getSummary(id, portions);
    }

    @GetMapping("/{id}/view")
    public RecipeView view(@PathVariable Long id) {
        return service.getView(id, imageLoader);
    }

    @PostMapping("/{id}/components")
    public ResponseEntity<Map<String, Object>> addComponent(@PathVariable Long id, @RequestParam String name, @RequestParam String description, @RequestParam int orderIndex) {
        Long componentId = service.addComponent(id, name, description, orderIndex);
        return ResponseEntity.created(URI.create("/api/components/" + componentId)).body(Map.of("id", componentId));
    }
}
