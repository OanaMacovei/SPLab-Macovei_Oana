package org.example.proj.cookbook.models;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import org.example.proj.cookbook.AbstractComposite;
import org.example.proj.cookbook.CookbookNode;
import org.example.proj.cookbook.CookbookVisitor;

@Entity
@DiscriminatorValue("COMPONENT")
public class Component extends AbstractComposite {
    private String description;
    private int orderIndex;

    public Component(String name, String description, int orderIndex) {
        super(name);
        this.description = description;
        this.orderIndex = orderIndex;
    }

    public Component() {}

    public String getDescription() {
        return description;
    }

    public int getOrderIndex() {
        return orderIndex;
    }

    @Override
    public boolean acceptsChild(CookbookNode child) {
        if (child.getNodeType() == NodeType.INSTRUCTION || child.getNodeType() == NodeType.PHOTO || child.getNodeType() == NodeType.INGREDIENT || child.getNodeType() == NodeType.TIMER) {
            return true;
        }
        else {
            return false;
        }
    }

    @Override
    public NodeType getNodeType() {
        return NodeType.COMPONENT;
    }

    @Override
    public void accept(CookbookVisitor visitor) {
        visitor.visit(this);
    }
}
