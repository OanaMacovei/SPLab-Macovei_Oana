package org.example.proj.cookbook;

import org.example.proj.cookbook.models.NodeType;
import org.example.proj.cookbook.models.Photo;
import org.example.proj.cookbook.view.PhotoView;

public class RealPhoto implements PhotoView {
    Photo photo;
    ImageLoader loader;

    public RealPhoto(Photo photo, ImageLoader loader) {
        this.photo = photo;
        this.loader = loader;
    }

    @Override
    public Long getId() {
        return photo.getId();
    }

    @Override
    public String getImageUrl() {
        return photo.getImageUrl();
    }

    @Override
    public String getCaption() {
        return photo.getCaption();
    }

    @Override
    public byte[] loadImage() {
        return loader.load(photo.getImageUrl());
    }

    @Override
    public String getName() {
        return photo.getName();
    }

    @Override
    public NodeType getNodeType() {
        return NodeType.PHOTO;
    }
}
