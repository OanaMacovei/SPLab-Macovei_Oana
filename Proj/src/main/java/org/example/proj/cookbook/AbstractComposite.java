package org.example.proj.cookbook;

import jakarta.persistence.CascadeType;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.OneToMany;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@MappedSuperclass
public abstract class AbstractComposite extends AbstractNode {

    @OneToMany(mappedBy = "parent", cascade = CascadeType.ALL, orphanRemoval = true, targetEntity = AbstractNode.class)
    private List<CookbookNode> children = new ArrayList<>();
    public AbstractComposite(String name) {
        super(name);
    }
    public AbstractComposite() {}
    public abstract boolean acceptsChild(CookbookNode child);

    @Override
    public List<CookbookNode> getChildren() {
        return Collections.unmodifiableList(children);
    }

    @Override
    public void add(CookbookNode child) {
        if (child == null) {
            throw new IllegalArgumentException("Cant add a null node to " + getNodeType());
        }
        if (child == this) {
            throw new IllegalArgumentException("A node cannot be its child");
        }
        if (child.getParent() != null) {
            throw new IllegalArgumentException("Node '" + child.getName() + "' has a parent already");
        }
        if (children.contains(child)) {
            throw new IllegalArgumentException("Node '" + child.getName() + "' is a child of '" + getName() + "'");
        }
        if (!acceptsChild(child)) {
            throw new IllegalArgumentException(getNodeType() + " cant contain " + child.getNodeType());
        }

        children.add(child);
        ((AbstractNode) child).setParent(this);
    }

    @Override
    public void remove(CookbookNode child) {
        if (child == null) {
            throw new IllegalArgumentException("Cannot remove a null node from " + getNodeType());
        }
        if (children.remove(child)) {
            ((AbstractNode) child).setParent(null);
        }
    }
}
