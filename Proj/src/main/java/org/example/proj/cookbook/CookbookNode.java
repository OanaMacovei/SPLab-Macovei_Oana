package org.example.proj.cookbook;

import java.util.List;

public interface CookbookNode {
    String getName();
    NodeType getNodeType();
    CookbookNode getParent();
    List<CookbookNode> getChildren();
    void add(CookbookNode child);
    void remove(CookbookNode child);
    void accept(CookbookVisitor visitor);
}
