package org.example.proj.cookbook.models;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import org.example.proj.cookbook.AbstractLeaf;
import org.example.proj.cookbook.CookbookVisitor;

@Entity
@DiscriminatorValue("PHOTO")
public class Photo extends AbstractLeaf {
    private String imageUrl;
    private String caption;

    public Photo(String name, String imageUrl, String caption) {
        super(name);
        this.imageUrl = imageUrl;
        this.caption = caption;
    }

    public Photo() {}

    public String getImageUrl() {
        return imageUrl;
    }

    public String getCaption() {
        return caption;
    }

    @Override
    public NodeType getNodeType() {
        return NodeType.PHOTO;
    }

    @Override
    public void accept(CookbookVisitor visitor) {
        visitor.visit(this);
    }
}
