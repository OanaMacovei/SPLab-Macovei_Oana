package org.example.proj.cookbook;

public class Ingredient extends AbstractLeaf {
    private double grams;

    public Ingredient(String name, double grams) {
        super(name);
        this.grams = grams;
    }

    public double getGrams() {
        return grams;
    }

    @Override
    public NodeType getNodeType() {
        return NodeType.INGREDIENT;
    }
}
