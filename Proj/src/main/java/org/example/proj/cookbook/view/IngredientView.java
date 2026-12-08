package org.example.proj.cookbook.view;

import org.example.proj.cookbook.models.NodeType;

public final class IngredientView implements LeafView {
    private final Long id;
    private final String name;
    private final double grams;

    public IngredientView(Long id, String name, double grams) {
        this.id = id;
        this.name = name;
        this.grams = grams;
    }

    @Override
    public Long getId() {
        return this.id;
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
