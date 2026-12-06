package org.example.proj.cookbook;

public class Main {
    public static void main(String[] args) {
        Recipe pasta = new Recipe("Pasta Carbonara", "Roman classic");
        Recipe clatite = new Recipe("Clatite cu ciocolata si banane", "Simplu si usor");

        Component boil = new Component("Boil the pasta", "Boil", 1);
        boil.add(new Ingredient("Flour", 250));
        boil.add(new Timer("Rest", 300, "Rest"));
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
    }
}
