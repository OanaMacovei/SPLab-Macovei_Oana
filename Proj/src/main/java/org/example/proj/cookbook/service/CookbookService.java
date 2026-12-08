package org.example.proj.cookbook.service;

import org.example.proj.cookbook.*;
import org.example.proj.cookbook.models.*;
import org.example.proj.cookbook.repository.ComponentRepository;
import org.example.proj.cookbook.repository.CookbookRepository;
import org.example.proj.cookbook.repository.IngredientRepository;
import org.example.proj.cookbook.repository.InstructionRepository;
import org.example.proj.cookbook.repository.NodeRepository;
import org.example.proj.cookbook.repository.PhotoRepository;
import org.example.proj.cookbook.repository.RecipeRepository;
import org.example.proj.cookbook.repository.TimerRepository;
import org.example.proj.cookbook.view.RecipeView;
import org.example.proj.cookbook.view.RecipeViewBuilder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CookbookService {

    private final CookbookRepository cookbooks;
    private final RecipeRepository recipes;
    private final ComponentRepository components;
    private final IngredientRepository ingredients;
    private final PhotoRepository photos;
    private final InstructionRepository instructions;
    private final TimerRepository timers;
    private final NodeRepository nodes;
    private final CookbookTreeRenderer renderer;
    private final RecipeViewBuilder builder;

    public CookbookService(CookbookRepository cookbooks, RecipeRepository recipes, ComponentRepository components, IngredientRepository ingredients, PhotoRepository photos, InstructionRepository instructions, TimerRepository timers, NodeRepository nodes, CookbookTreeRenderer renderer, RecipeViewBuilder builder) {
        this.cookbooks = cookbooks;
        this.recipes = recipes;
        this.components = components;
        this.ingredients = ingredients;
        this.photos = photos;
        this.instructions = instructions;
        this.timers = timers;
        this.nodes = nodes;
        this.renderer = renderer;
        this.builder = builder;
    }

    @Transactional
    public Long createCookbook(String name, String description) {
        return cookbooks.save(new Cookbook(name, description)).getId();
    }

    @Transactional
    public Long addRecipe(Long cookbookId, String name, String description) {
        Cookbook cookbook = cookbooks.findById(cookbookId)
                .orElseThrow(() -> new IllegalArgumentException("No cookbook with id " + cookbookId));

        Recipe recipe = new Recipe(name, description);
        cookbook.add(recipe);
        return recipes.save(recipe).getId();
    }

    @Transactional
    public Long addComponent(Long recipeId, String name, String description, int orderIndex) {
        Recipe recipe = recipes.findById(recipeId)
                .orElseThrow(() -> new IllegalArgumentException("No recipe with id " + recipeId));

        Component component = new Component(name, description, orderIndex);
        recipe.add(component);
        return components.save(component).getId();
    }

    @Transactional
    public Long addIngredient(Long componentId, String name, double grams) {
        Component component = components.findById(componentId)
                .orElseThrow(() -> new IllegalArgumentException("No component with id " + componentId));

        Ingredient ingredient = new Ingredient(name, grams);
        component.add(ingredient);
        return ingredients.save(ingredient).getId();
    }

    @Transactional
    public Long addPhoto(Long componentId, String name, String imageUrl, String caption) {
        Component component = components.findById(componentId)
                .orElseThrow(() -> new IllegalArgumentException("No component with id " + componentId));

        Photo photo = new Photo(name, imageUrl, caption);
        component.add(photo);
        return photos.save(photo).getId();
    }

    @Transactional
    public Long addInstruction(Long componentId, String name, String text, int orderIndex) {
        Component component = components.findById(componentId)
                .orElseThrow(() -> new IllegalArgumentException("No component with id " + componentId));

        Instruction instruction = new Instruction(name, text, orderIndex);
        component.add(instruction);
        return instructions.save(instruction).getId();
    }

    @Transactional
    public Long addTimer(Long componentId, String name, int seconds, String label) {
        Component component = components.findById(componentId)
                .orElseThrow(() -> new IllegalArgumentException("No component with id " + componentId));

        Timer timer = new Timer(name, seconds, label);
        component.add(timer);
        return timers.save(timer).getId();
    }

    @Transactional(readOnly = true)
    public List<String> getTree(Long cookbookId) {
        Cookbook cookbook = cookbooks.findById(cookbookId)
                .orElseThrow(() -> new IllegalArgumentException("No cookbook with id " + cookbookId));
        return renderer.render(cookbook);
    }

    @Transactional(readOnly = true)
    public RecipeSummary getSummary(Long recipeId, int portions) {
        Recipe recipe = recipes.findById(recipeId)
                .orElseThrow(() -> new IllegalArgumentException("No recipe with id " + recipeId));

        RecipeSummaryVisitor visitor = new RecipeSummaryVisitor();
        recipe.accept(visitor);
        RecipeSummary summary = visitor.getSummary();

        PortionStrategy strategy = strategyFor(portions);
        double scaledGrams = strategy.scaleGrams(summary.getTotalGrams(), recipe.getServings());
        return summary.withTotalGrams(scaledGrams);
    }

    private PortionStrategy strategyFor(int portions) {
        if (portions < 1) {
            throw new IllegalArgumentException("At least one portion is required");
        }
        if (portions == 1) {
            return new SinglePortionsStrategy();
        }
        if (portions == 2) {
            return new StandardPortionsStrategy();
        }
        return new CustomPortionsStrategy(portions);
    }

    @Transactional(readOnly = true)
    public RecipeView getView(Long recipeId, ImageLoader loader) {
        Recipe recipe = recipes.findById(recipeId)
                .orElseThrow(() -> new IllegalArgumentException("No recipe with id " + recipeId));
        return builder.build(recipe, loader);
    }

    @Transactional(readOnly = true)
    public List<Cookbook> listCookbooks() {
        return cookbooks.findAll();
    }

    @Transactional(readOnly = true)
    public List<Recipe> listRecipes(Long cookbookId) {
        if (!cookbooks.existsById(cookbookId)) {
            throw new IllegalArgumentException("No cookbook with id " + cookbookId);
        }
        return recipes.findByParentId(cookbookId);
    }

    @Transactional
    public void deleteNode(Long nodeId) {
        AbstractNode node = nodes.findById(nodeId)
                .orElseThrow(() -> new IllegalArgumentException("No node with id " + nodeId));
        nodes.delete(node);
    }
}
