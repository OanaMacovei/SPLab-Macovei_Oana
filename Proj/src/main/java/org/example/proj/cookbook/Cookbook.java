package org.example.proj.cookbook;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("COOKBOOK")
public class Cookbook extends AbstractComposite {
    private String description;

    public Cookbook(String name, String description) {
        super(name);
        this.description = description;
    }

    public Cookbook() {}

    public String getDescription() {
        return description;
    }

    @Override
    public boolean acceptsChild(CookbookNode child) {
        return child.getNodeType() == NodeType.RECIPE;
    }

    @Override
    public NodeType getNodeType() {
        return NodeType.COOKBOOK;
    }

    @Override
    public void accept(CookbookVisitor visitor) {
        visitor.visit(this);
    }
}
