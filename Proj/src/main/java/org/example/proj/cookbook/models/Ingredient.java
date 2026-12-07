package org.example.proj.cookbook.models;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import org.example.proj.cookbook.AbstractLeaf;
import org.example.proj.cookbook.CookbookVisitor;

@Entity
@DiscriminatorValue("INGREDIENT")
public class Ingredient extends AbstractLeaf {
    private double grams;

    public Ingredient(String name, double grams) {
        super(name);
        this.grams = grams;
    }

    public Ingredient() {}

    public double getGrams() {
        return grams;
    }

    @Override
    public NodeType getNodeType() {
        return NodeType.INGREDIENT;
    }

    @Override
    public void accept(CookbookVisitor visitor) {
        visitor.visit(this);
    }
}
