package org.example.proj.cookbook;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("INSTRUCTION")
public class Instruction extends AbstractLeaf {
    private String text;
    private int orderIndex;

    public Instruction(String name, String text, int orderIndex) {
        super(name);
        this.text = text;
        this.orderIndex = orderIndex;
    }

    public Instruction() {}

    public String getText() {
        return text;
    }

    public int getOrderIndex() {
        return orderIndex;
    }

    @Override
    public NodeType getNodeType() {
        return NodeType.INSTRUCTION;
    }

    @Override
    public void accept(CookbookVisitor visitor) {
        visitor.visit(this);
    }
}
