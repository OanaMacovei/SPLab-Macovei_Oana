package org.example.proj.cookbook.models;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import org.example.proj.cookbook.AbstractComposite;
import org.example.proj.cookbook.CookbookNode;
import org.example.proj.cookbook.CookbookVisitor;

@Entity
@DiscriminatorValue("RECIPE")
public class Recipe extends AbstractComposite {
    private String description;
    private int servings;

    public Recipe(String name, String description) {
        this(name, description, 2);
    }

    public Recipe(String name, String description, int servings) {
        super(name);
        if (servings < 1) {
            throw new IllegalArgumentException("O reteta are nevoie de cel putin o portie!");
        }
        this.description = description;
        this.servings = servings;
    }

    public Recipe() {}

    public String getDescription() {
        return description;
    }

    public int getServings() {
        return servings;
    }

    public void setServings(int servings) {
        if (servings < 1) {
            throw new IllegalArgumentException("O reteta are nevoie de cel putin o portie!");
        }
        this.servings = servings;
    }

    @Override
    public boolean acceptsChild(CookbookNode child) {
        return child.getNodeType() == NodeType.COMPONENT;
    }

    @Override
    public NodeType getNodeType() {
        return NodeType.RECIPE;
    }

    @Override
    public void accept(CookbookVisitor visitor) {
        visitor.visit(this);
    }
}
