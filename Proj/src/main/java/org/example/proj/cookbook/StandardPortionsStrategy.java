package org.example.proj.cookbook;

public class StandardPortionsStrategy implements PortionStrategy{
    @Override
    public double scaleGrams(double grams, int servings) {
        return grams * 2 / servings;
    }
}
