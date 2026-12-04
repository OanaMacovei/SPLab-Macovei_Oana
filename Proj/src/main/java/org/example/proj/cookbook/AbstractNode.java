package org.example.proj.cookbook;

public abstract class AbstractNode implements CookbookNode {
    public String name;
    public CookbookNode parent;

    public AbstractNode(String name) {
        this.name = name;
    }

    @Override
    public String getName() {
        return this.name;
    }

    @Override
    public CookbookNode getParent() {
        return this.parent;
    }

    @Override
    public abstract NodeType getNodeType();

    void setParent(CookbookNode parent) {
        this.parent = parent;
    }
}
