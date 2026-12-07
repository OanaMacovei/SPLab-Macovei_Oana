package org.example.proj.cookbook;

import jakarta.persistence.EntityManager;
import org.example.proj.cookbook.models.*;
import org.example.proj.cookbook.repository.CookbookRepository;
import org.example.proj.cookbook.repository.RecipeRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@DataJpaTest
class CookbookPersistanceTest {

    @Autowired
    private CookbookRepository cookbooks;

    @Autowired
    private RecipeRepository recipes;

    @Autowired
    private EntityManager em;

    private Cookbook sampleCookbook() {
        Cookbook cookbook = new Cookbook("Italian Cookbook", "Classics");
        cookbook.add(sampleRecipe());
        return cookbook;
    }

    private Recipe sampleRecipe() {
        Recipe pasta = new Recipe("Pasta Carbonara", "Roman classic");

        Component boil = new Component("Boil the pasta", "Bring salted water to a boil", 1);
        boil.add(new Instruction("Boil water", "Boil salted water", 1));
        boil.add(new Ingredient("Flour", 250));
        boil.add(new Timer("Rest", 300, "Rest the dough"));
        boil.add(new Photo("Finished", "carbonara.jpg", "Finished dish"));

        Component sauce = new Component("Make the sauce", "Eggs and cheese", 2);
        sauce.add(new Ingredient("Eggs", 120));

        pasta.add(boil);
        pasta.add(sauce);
        return pasta;
    }

    @Test
    void savesAndReloadsWholeTree() {
        Cookbook cookbook = sampleCookbook();

        cookbooks.save(cookbook);
        em.flush();
        em.clear();

        Cookbook reloaded = cookbooks.findById(cookbook.getId()).orElseThrow();

        assertEquals("Italian Cookbook", reloaded.getName());
        assertEquals("Classics", reloaded.getDescription());
        assertNotNull(reloaded.getId());

        Recipe recipe = child(reloaded, "Pasta Carbonara", Recipe.class);
        assertEquals("Roman classic", recipe.getDescription());
        assertEquals(2, recipe.getServings());
        assertEquals(2, recipe.getChildren().size());

        Component boil = child(recipe, "Boil the pasta", Component.class);
        assertEquals("Bring salted water to a boil", boil.getDescription());
        assertEquals(1, boil.getOrderIndex());
        assertEquals(4, boil.getChildren().size());

        List<Ingredient> ingredients = childrenOfType(boil, Ingredient.class);
        assertEquals(1, ingredients.size());
        assertEquals(250.0, ingredients.get(0).getGrams(), 0.001);

        List<Timer> timers = childrenOfType(boil, Timer.class);
        assertEquals(300, timers.get(0).getSeconds());
        assertEquals("Rest the dough", timers.get(0).getLabel());

        List<Instruction> instructions = childrenOfType(boil, Instruction.class);
        assertEquals("Boil salted water", instructions.get(0).getText());
        assertEquals(1, instructions.get(0).getOrderIndex());

        List<Photo> photos = childrenOfType(boil, Photo.class);
        assertEquals("carbonara.jpg", photos.get(0).getImageUrl());
        assertEquals("Finished dish", photos.get(0).getCaption());

        Component sauce = child(recipe, "Make the sauce", Component.class);
        assertEquals(1, sauce.getChildren().size());

        // owning side: parent_id points back up the tree
        assertEquals(recipe.getId(), boil.getParent().getId());
        assertEquals(reloaded.getId(), recipe.getParent().getId());
        assertEquals(boil.getId(), ingredients.get(0).getParent().getId());

        // cascade persisted the whole graph
        assertAllNodesHaveIds(reloaded);
        assertEquals(9, countNodes(reloaded));
    }

    @Test
    void savingARecipeRootCascadesToItsChildren() {
        Recipe recipe = sampleRecipe();

        recipes.save(recipe);
        em.flush();
        em.clear();

        Recipe reloaded = recipes.findById(recipe.getId()).orElseThrow();

        assertEquals(2, reloaded.getChildren().size());
        assertEquals(8, countNodes(reloaded));
    }

    @Test
    void deletingCookbookRemovesWholeSubtree() {
        Cookbook cookbook = sampleCookbook();
        cookbooks.save(cookbook);
        em.flush();
        em.clear();

        cookbooks.deleteById(cookbook.getId());
        em.flush();
        em.clear();

        assertEquals(0, cookbooks.count());
        assertEquals(0, recipes.count());
        assertEquals(0, countAllNodes());
    }

    private static <T extends CookbookNode> T child(CookbookNode parent, String name, Class<T> type) {
        return parent.getChildren().stream()
                .filter(type::isInstance)
                .map(type::cast)
                .filter(c -> c.getName().equals(name))
                .findFirst()
                .orElseThrow(() -> new AssertionError(
                        "No " + type.getSimpleName() + " named '" + name + "' under '" + parent.getName() + "'"));
    }

    private static <T> List<T> childrenOfType(CookbookNode parent, Class<T> type) {
        return parent.getChildren().stream()
                .filter(type::isInstance)
                .map(type::cast)
                .toList();
    }

    private static void assertAllNodesHaveIds(CookbookNode node) {
        assertNotNull(((AbstractNode) node).getId(), "Missing id for '" + node.getName() + "'");
        for (CookbookNode childNode : node.getChildren()) {
            assertAllNodesHaveIds(childNode);
        }
    }

    private static int countNodes(CookbookNode node) {
        int count = 1;
        for (CookbookNode childNode : node.getChildren()) {
            count += countNodes(childNode);
        }
        return count;
    }

    private long countAllNodes() {
        return em.createQuery("select count(n) from AbstractNode n", Long.class).getSingleResult();
    }
}
