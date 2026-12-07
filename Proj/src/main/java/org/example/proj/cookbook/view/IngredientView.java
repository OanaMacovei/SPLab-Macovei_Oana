package org.example.proj.cookbook.view;

import org.example.proj.cookbook.models.NodeType;

public final class IngredientView implements LeafView {
    private final String name;
    private final double grams;

    public IngredientView(String name, double grams) {
        this.name = name;
        this.grams = grams;
    }

    @Override
    public String getName() {
        return this.name;
    }

    public double getGrams() {
        return this.grams;
    }

    @Override
    public NodeType getNodeType() {
        return NodeType.INGREDIENT;
    }
}
