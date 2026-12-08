package org.example.proj.cookbook.view;

import org.example.proj.cookbook.models.NodeType;

public final class InstructionView implements LeafView {
    private final Long id;
    private final String name, text;
    private final int orderIndex;

    public InstructionView(Long id, String name, String text, int orderIndex) {
        this.id = id;
        this.name = name;
        this.text = text;
        this.orderIndex = orderIndex;
    }

    @Override
    public Long getId() {
        return this.id;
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
