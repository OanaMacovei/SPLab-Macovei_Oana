package org.example.proj.cookbook;

public final class RecipeSummary {
    private final double totalGrams;
    private final int totalSeconds;
    private final int instructionCount;
    private final int photoCount;
    private final int ingredientCount;

    public RecipeSummary(double totalGrams, int totalSeconds, int instructionCount, int photoCount, int ingredientCount) {
        this.totalGrams = totalGrams;
        this.totalSeconds = totalSeconds;
        this.instructionCount = instructionCount;
        this.photoCount = photoCount;
        this.ingredientCount = ingredientCount;
    }

    public double getTotalGrams() {
        return this.totalGrams;
    }

    public int getTotalSeconds() {
        return this.totalSeconds;
    }

    public int getInstructionCount() {
        return this.instructionCount;
    }

    public int getPhotoCount() {
        return this.photoCount;
    }

    public int getIngredientCount() {
        return this.ingredientCount;
    }
}
