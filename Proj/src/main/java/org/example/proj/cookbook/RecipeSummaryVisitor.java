package org.example.proj.cookbook;

import org.example.proj.cookbook.models.*;

public class RecipeSummaryVisitor implements CookbookVisitor {
    private double totalGrams;
    private int totalSeconds, instructionCount, photoCount, ingredientCount;

    @Override
    public void visit(Cookbook cookbook) {
        visitChildren(cookbook);
    }

    @Override
    public void visit(Recipe recipe) {
        visitChildren(recipe);
    }

    @Override
    public void visit(Component component) {
        visitChildren(component);
    }

    @Override
    public void visit(Instruction instruction) {
        instructionCount++;
    }

    @Override
    public void visit(Photo photo) {
        photoCount++;
    }

    @Override
    public void visit(Ingredient ingredient) {
        totalGrams += ingredient.getGrams();
        ingredientCount++;
    }

    @Override
    public void visit(Timer timer) {
        totalSeconds += timer.getSeconds();
    }

    // snapshot la summary dupa ce visitorul a luat toate informatiile din clase
    public RecipeSummary getSummary() {
        return new RecipeSummary(totalGrams, totalSeconds, instructionCount, photoCount, ingredientCount);
    }

    private void visitChildren(CookbookNode node) {
        for (CookbookNode child : node.getChildren()) {
            child.accept(this);
        }
    }
}
