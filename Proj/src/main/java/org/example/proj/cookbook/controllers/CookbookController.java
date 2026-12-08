package org.example.proj.cookbook.controllers;

import org.example.proj.cookbook.models.Cookbook;
import org.example.proj.cookbook.service.CookbookService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/cookbooks")
public class CookbookController {
    private CookbookService service;

    public CookbookController(CookbookService service) {
        this.service = service;
    }

    @GetMapping
    public List<Map<String, Object>> list() {
        return service.listCookbooks().stream().map(CookbookController::asMap).toList();
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> create(@RequestParam String name, @RequestParam String description) {
        Long id = service.createCookbook(name, description);
        return ResponseEntity.created(URI.create("/api/cookbooks/" + id)).body(Map.of("id", id));
    }

    @GetMapping("/{id}/tree")
    public List<String> tree(@PathVariable Long id) {
        return service.getTree(id);
    }

    @GetMapping("/{id}/recipes")
    public List<Map<String, Object>> recipes(@PathVariable Long id) {
        return service.listRecipes(id).stream()
                .map(r -> {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("id", r.getId());
                    m.put("name", r.getName());
                    m.put("servings", r.getServings());
                    return m;
                }).toList();
    }

    @PostMapping("/{id}/recipes")
    public ResponseEntity<Map<String, Object>> addRecipe(@PathVariable Long id, @RequestParam String name, @RequestParam String description) {
        Long recipeId = service.addRecipe(id, name, description);
        return ResponseEntity.created(URI.create("/api/recipes/" + recipeId)).body(Map.of("id", recipeId));
    }

    private static Map<String, Object> asMap(Cookbook cookbook) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", cookbook.getId());
        m.put("name", cookbook.getName());
        m.put("description", cookbook.getDescription());
        return m;
    }
}
