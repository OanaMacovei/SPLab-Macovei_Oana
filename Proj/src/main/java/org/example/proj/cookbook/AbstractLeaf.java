package org.example.proj.cookbook;

import java.util.List;

public abstract class AbstractLeaf extends AbstractNode {

    protected AbstractLeaf(String name) {
        super(name);
    }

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
