package org.example.proj.cookbook.view;

import org.example.proj.cookbook.models.NodeType;

public final class TimerView implements LeafView {
    private final Long id;
    private final String name, label;
    private final int seconds;

    public TimerView(Long id, String name, int seconds, String label) {
        this.id = id;
        this.name = name;
        this.seconds = seconds;
        this.label = label;
    }

    @Override
    public Long getId() {
        return this.id;
    }

    @Override
    public String getName() {
        return this.name;
    }

    public int getSeconds() {
        return this.seconds;
    }

    public String getLabel() {
        return this.label;
    }

    @Override
    public NodeType getNodeType() {
        return NodeType.TIMER;
    }
}
