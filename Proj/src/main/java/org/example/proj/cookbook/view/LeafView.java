package org.example.proj.cookbook.view;

import org.example.proj.cookbook.models.NodeType;

public interface LeafView {
    Long getId();
    String getName();
    NodeType getNodeType();
}
