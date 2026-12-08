package org.example.proj.cookbook.events;

public class NodeChangedEvent {
    private final Long nodeId;

    public NodeChangedEvent(Long nodeId) {
        this.nodeId = nodeId;
    }

    public Long getNodeId() {
        return this.nodeId;
    }
}
