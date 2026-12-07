package org.example.proj.cookbook.view;

import org.example.proj.cookbook.models.NodeType;

public final class InstructionView implements LeafView {
    private final String name, text;
    private final int orderIndex;

    public InstructionView(String name, String text, int orderIndex) {
        this.name = name;
        this.text = text;
        this.orderIndex = orderIndex;
    }

    @Override
    public String getName() {
        return this.name;
    }

    public String getText() {
        return this.text;
    }

    public int getOrderIndex() {
        return this.orderIndex;
    }

    @Override
    public NodeType getNodeType() {
        return NodeType.INSTRUCTION;
    }
}
