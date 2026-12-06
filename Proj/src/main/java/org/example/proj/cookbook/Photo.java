package org.example.proj.cookbook;

public class Photo extends AbstractLeaf {
    private String imageUrl;
    private String caption;

    public Photo(String name, String imageUrl, String caption) {
        super(name);
        this.imageUrl = imageUrl;
        this.caption = caption;
    }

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
