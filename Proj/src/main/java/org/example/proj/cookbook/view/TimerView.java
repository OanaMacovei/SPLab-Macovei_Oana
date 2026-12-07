package org.example.proj.cookbook.view;

import org.example.proj.cookbook.models.NodeType;

public final class TimerView implements LeafView {
    private final String name, label;
    private final int seconds;

    public TimerView(String name, int seconds, String label) {
        this.name = name;
        this.seconds = seconds;
        this.label = label;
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
