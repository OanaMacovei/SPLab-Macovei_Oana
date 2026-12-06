package org.example.proj.cookbook.view;

import java.util.List;

public class RecipeView {
    private String name, description;
    private int servings;
    private List<ComponentView> components;

    public RecipeView(String name, String description, int servings, List<ComponentView> components) {
        this.name = name;
        this.description = description;
        this.servings = servings;
        this.components = components;
    }

    public String getName() {
        return this.name;
    }

    public String getDescription() {
        return this.description;
    }

    public int getServings() {
        return this.servings;
    }

    public List<ComponentView> getComponents() {
        return this.components;
    }
}
