package org.example.proj.cookbook;

public class CustomPortionsStrategy implements PortionStrategy {
    private int portion;

    public CustomPortionsStrategy(int portion) {
        if (portion < 1) {
            throw new IllegalArgumentException("At least one portion in required");
        }
        this.portion = portion;
    }

    @Override
    public double scaleGrams(double grams, int servings) {
        return grams * portion / servings;
    }
}
