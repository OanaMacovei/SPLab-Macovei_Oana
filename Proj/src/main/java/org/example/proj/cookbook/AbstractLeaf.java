package org.example.proj.cookbook;

import jakarta.persistence.MappedSuperclass;

import java.util.List;

@MappedSuperclass
public abstract class AbstractLeaf extends AbstractNode {

    public AbstractLeaf(String name) {
        super(name);
    }

    public AbstractLeaf() {}

    @Override
    public final List<CookbookNode> getChildren() {
        return List.of();
    }

    @Override
    public final void add(CookbookNode child) {
        throw new UnsupportedOperationException("Leaf node " + getNodeType() + " cannot contain children");
    }

    @Override
    public final void remove(CookbookNode child) {
        throw new UnsupportedOperationException("Leaf node " + getNodeType() + " cannot contain children");
    }
}
