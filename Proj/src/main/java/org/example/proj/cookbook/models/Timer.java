package org.example.proj.cookbook.models;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import org.example.proj.cookbook.AbstractLeaf;
import org.example.proj.cookbook.CookbookVisitor;

@Entity
@DiscriminatorValue("TIMER")
public class Timer extends AbstractLeaf {
    private int seconds;
    private String label;

    public Timer(String name, int seconds, String label) {
        super(name);
        this.seconds = seconds;
        this.label = label;
    }

    public Timer() {}

    public int getSeconds() {
        return seconds;
    }

    public String getLabel() {
        return label;
    }

    @Override
    public NodeType getNodeType() {
        return NodeType.TIMER;
    }

    @Override
    public void accept(CookbookVisitor visitor) {
        visitor.visit(this);
    }
}
