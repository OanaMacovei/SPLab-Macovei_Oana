package org.example.proj.cookbook;

public class Cookbook extends AbstractComposite {
    private String description;

    public Cookbook(String name, String description) {
        super(name);
        this.description = description;
    }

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
