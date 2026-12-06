package org.example.proj.cookbook;

public class SinglePortionsStrategy implements PortionStrategy{
    @Override
    public double scaleGrams(double grams, int servings) {
        return grams / servings;
    }
}
