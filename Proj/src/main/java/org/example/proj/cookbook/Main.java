package org.example.proj.cookbook;

import org.example.proj.cookbook.models.*;
import org.example.proj.cookbook.view.PhotoView;
import org.example.proj.cookbook.view.RecipeView;
import org.example.proj.cookbook.view.RecipeViewBuilder;

import java.util.concurrent.atomic.AtomicInteger;

public class Main {
    public static void main(String[] args) {
        Recipe pasta = new Recipe("Pasta Carbonara", "Roman classic");
        Recipe clatite = new Recipe("Clatite cu ciocolata si banane", "Simplu si usor");

        Component boil = new Component("Boil the pasta", "Boil", 1);
        boil.add(new Ingredient("Flour", 250));
        boil.add(new Timer("Rest", 300, "Rest"));
        boil.add(new Photo("Finished", "carbonara.jpg", "Finished dish"));
        pasta.add(boil);

        RecipeSummaryVisitor visitor = new RecipeSummaryVisitor();
        pasta.accept(visitor);
        RecipeSummary summary = visitor.getSummary();
        PortionStrategy strategy = new CustomPortionsStrategy(4);
        RecipeSummary scaledPortions = summary.withTotalGrams(strategy.scaleGrams(summary.getTotalGrams(), pasta.getServings()));

        Component aluat = new Component("Creeare componenta", "Dat la mixer", 1);
        aluat.add(new Ingredient("Ou", 100));
        aluat.add(new Ingredient("Lapte", 250));
        aluat.add(new Instruction("Amestec", "Pentru cateva minute", 2));
        clatite.add(aluat);

        RecipeSummaryVisitor visitor2 = new RecipeSummaryVisitor();
        clatite.accept(visitor2);
        RecipeSummary summary2 = visitor2.getSummary();


        System.out.println();
        System.out.println("=== Summary for '" + pasta.getName() + "' ===");
        System.out.println("grams=" + scaledPortions.getTotalGrams());
        System.out.println("seconds=" + scaledPortions.getTotalSeconds());
        System.out.println("instructions=" + scaledPortions.getInstructionCount());
        System.out.println("photos=" + scaledPortions.getPhotoCount());
        System.out.println("ingredients=" + scaledPortions.getIngredientCount());

        System.out.println();
        System.out.println("=== Summary for '" + clatite.getName() + "' ===");
        System.out.println("grams=" + summary2.getTotalGrams());
        System.out.println("seconds=" + summary2.getTotalSeconds());
        System.out.println("instructions=" + summary2.getInstructionCount());
        System.out.println("photos=" + summary2.getPhotoCount());
        System.out.println("ingredients=" + summary2.getIngredientCount());

        AtomicInteger imageLoads = new AtomicInteger();
        ImageLoader loader = url -> {
            imageLoads.incrementAndGet();
            return ("bytes:" + url).getBytes();
        };

        RecipeView view = new RecipeViewBuilder().build(pasta, loader);

        System.out.println();
        System.out.println("=== View for '" + view.getName() + "' ===");
        view.getComponents().forEach(component -> {
            System.out.println("Component: " + component.getName());
            component.getItems().forEach(item -> System.out.println("  " + item.getNodeType() + ": " + item.getName()));
        });

        PhotoView viewPhoto = view.getComponents().stream()
                .flatMap(component -> component.getItems().stream())
                .filter(PhotoView.class::isInstance)
                .map(PhotoView.class::cast)
                .findFirst()
                .orElseThrow();

        System.out.println("photo url=" + viewPhoto.getImageUrl() + ", loads=" + imageLoads.get());
        viewPhoto.loadImage();
        viewPhoto.loadImage();
        System.out.println("photo loads after two calls=" + imageLoads.get());
    }
}
