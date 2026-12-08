package org.example.proj.cookbook.view;

import java.util.List;

public final class ComponentView {
    private final Long id;
    private final String name, description;
    private final int orderIndex;
    private final List<LeafView> items;

    public ComponentView(Long id, String name, String description, int orderIndex, List<LeafView> items) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.orderIndex = orderIndex;
        this.items = List.copyOf(items);
    }

    public Long getId() {
        return this.id;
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
