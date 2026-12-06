package org.example.proj.cookbook.view;

public interface PhotoView extends LeafView {
    String getImageUrl();
    String getCaption();
    byte[] loadImage();
}
