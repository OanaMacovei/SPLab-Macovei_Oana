package org.example.proj.cookbook;

import jakarta.persistence.*;
import org.example.proj.cookbook.models.NodeType;

@Entity
@Table(name = "node")
@Inheritance(strategy = InheritanceType.JOINED)
@DiscriminatorColumn(name = "node_type")
public abstract class AbstractNode implements CookbookNode {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    public String name;

    @ManyToOne
    @JoinColumn(name = "parent_id")
    private AbstractNode parent;

    public AbstractNode(String name) {
        this.name = name;
    }

    public AbstractNode() {}

    @Override
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    @Override
    public String getName() {
        return this.name;
    }

    @Override
    public CookbookNode getParent() {
        return this.parent;
    }

    @Override
    public abstract NodeType getNodeType();

    void setParent(AbstractNode parent) {
        this.parent = parent;
    }
}
