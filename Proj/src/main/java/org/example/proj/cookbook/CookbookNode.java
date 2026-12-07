package org.example.proj.cookbook;

import org.example.proj.cookbook.models.NodeType;

import java.util.List;

public interface CookbookNode {
    Long getId();
    String getName();
    NodeType getNodeType();
    CookbookNode getParent();
    List<CookbookNode> getChildren();
    void add(CookbookNode child);
    void remove(CookbookNode child);
    void accept(CookbookVisitor visitor);
}
