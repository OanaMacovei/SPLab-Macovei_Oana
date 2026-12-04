package org.example.proj.cookbook;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CookbookTreeRendererTest {

    private final CookbookTreeRenderer renderer = new CookbookTreeRenderer();

    private Cookbook sampleCookbook() {
        Cookbook cookbook = new Cookbook("Italian Cookbook", "Classics");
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
        cookbook.add(pasta);
        return cookbook;
    }
}
