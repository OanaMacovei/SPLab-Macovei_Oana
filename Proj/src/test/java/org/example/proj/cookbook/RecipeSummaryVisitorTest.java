package org.example.proj.cookbook;

import org.example.proj.cookbook.models.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RecipeSummaryVisitorTest {

    private RecipeSummary summarize(CookbookNode node) {
        RecipeSummaryVisitor visitor = new RecipeSummaryVisitor();
        node.accept(visitor);
        return visitor.getSummary();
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
    void emptyRecipeHasZeroTotals() {
        RecipeSummary summary = summarize(new Recipe("Empty", "Nothing to cook"));

        assertEquals(0.0, summary.getTotalGrams(), 0.001);
        assertEquals(0, summary.getTotalSeconds());
        assertEquals(0, summary.getInstructionCount());
        assertEquals(0, summary.getPhotoCount());
        assertEquals(0, summary.getIngredientCount());
    }

    @Test
    void summarizesWholeCookbook() {
        Cookbook cookbook = new Cookbook("Breakfast Book", "Two recipes");
        cookbook.add(sampleRecipe());

        Recipe omelette = new Recipe("Omelette", "Quick breakfast");
        Component beat = new Component("Beat the eggs", "Beat until smooth", 1);
        beat.add(new Ingredient("Eggs", 100));
        beat.add(new Timer("Cook", 120, "Cook the omelette"));
        omelette.add(beat);
        cookbook.add(omelette);

        RecipeSummary summary = summarize(cookbook);

        assertEquals(470.0, summary.getTotalGrams(), 0.001);
        assertEquals(420, summary.getTotalSeconds());
        assertEquals(1, summary.getInstructionCount());
        assertEquals(1, summary.getPhotoCount());
        assertEquals(3, summary.getIngredientCount());
    }
}
