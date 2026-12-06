package org.example.proj.cookbook.view;

import java.util.List;

public final class ComponentView {
    private final String name, description;
    private final int orderIndex;
    private final List<LeafView> items;

    public ComponentView(String name, String description, int orderIndex, List<LeafView> items) {
        this.name = name;
        this.description = description;
        this.orderIndex = orderIndex;
        this.items = List.copyOf(items);
    }

    public String getName() {
        return this.name;
    }

    public String getDescription() {
        return this.description;
    }

    public int getOrderIndex() {
        return this.orderIndex;
    }

    public List<LeafView> getItems() {
        return this.items;
    }
}
