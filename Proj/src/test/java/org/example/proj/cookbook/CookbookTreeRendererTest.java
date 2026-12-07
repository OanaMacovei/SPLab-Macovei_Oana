package org.example.proj.cookbook;

import org.example.proj.cookbook.models.*;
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

    @Test
    void rendersTreeInPreOrderWithIndentation() {
        List<String> lines = renderer.render(sampleCookbook());

        assertEquals(List.of(
                "Italian Cookbook",
                "  Pasta Carbonara",
                "    Boil the pasta",
                "      Boil water",
                "      Flour",
                "      Rest",
                "      Finished",
                "    Make the sauce",
                "      Eggs"
        ), lines);
    }

    @Test
    void rejectsNullRoot() {
        assertThrows(IllegalArgumentException.class, () -> renderer.render(null));
    }

    @Test
    void leafHasNoChildrenAndCannotAcceptAny() {
        Ingredient flour = new Ingredient("Flour", 250);

        assertTrue(flour.getChildren().isEmpty());
        assertThrows(UnsupportedOperationException.class,
                () -> flour.add(new Ingredient("Sugar", 10)));
        assertThrows(UnsupportedOperationException.class,
                () -> flour.remove(new Ingredient("Sugar", 10)));
    }

    @Test
    void childrenListIsUnmodifiable() {
        Cookbook cookbook = sampleCookbook();

        assertThrows(UnsupportedOperationException.class,
                () -> cookbook.getChildren().clear());
    }

    @Test
    void compositeRejectsWrongChildType() {
        Cookbook cookbook = new Cookbook("Book", "desc");

        assertThrows(IllegalArgumentException.class,
                () -> cookbook.add(new Component("Not a recipe", "desc", 1)));
    }

    @Test
    void compositeRejectsDuplicateAndAlreadyAttachedNodes() {
        Recipe pasta = new Recipe("Pasta", "desc");
        Component boil = new Component("Boil", "desc", 1);
        pasta.add(boil);

        assertThrows(IllegalArgumentException.class, () -> pasta.add(boil));

        Recipe soup = new Recipe("Soup", "desc");
        assertThrows(IllegalArgumentException.class, () -> soup.add(boil));
    }

    @Test
    void removeDetachesChildAndIsIdempotent() {
        Recipe pasta = new Recipe("Pasta", "desc");
        Component boil = new Component("Boil", "desc", 1);
        pasta.add(boil);

        assertEquals(pasta, boil.getParent());

        pasta.remove(boil);
        assertNull(boil.getParent());
        assertTrue(pasta.getChildren().isEmpty());

        pasta.remove(boil); // already detached: silent no-op
        assertTrue(pasta.getChildren().isEmpty());
    }
}
