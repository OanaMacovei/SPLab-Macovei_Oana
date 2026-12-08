package org.example.proj.cookbook;

import org.example.proj.cookbook.models.NodeType;
import org.example.proj.cookbook.view.PhotoView;

public class ProxyPhoto implements PhotoView {
    private final RealPhoto realPhoto;
    private boolean loaded;
    private byte[] image;

    public ProxyPhoto(RealPhoto realPhoto) {
        this.realPhoto = realPhoto;
    }

    @Override
    public byte[] loadImage() {
        if (!loaded) {
            image = realPhoto.loadImage();
            loaded = true;
        }
        return image;
    }

    @Override
    public Long getId() {
        return realPhoto.getId();
    }

    @Override
    public String getImageUrl() {
        return realPhoto.getImageUrl();
    }

    @Override
    public String getCaption() {
        return realPhoto.getCaption();
    }


    @Override
    public String getName() {
        return realPhoto.getName();
    }

    @Override
    public NodeType getNodeType() {
        return realPhoto.getNodeType();
    }
}
