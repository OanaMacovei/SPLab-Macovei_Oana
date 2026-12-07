package org.example.proj.cookbook.view;

import org.example.proj.cookbook.models.Component;
import org.example.proj.cookbook.ImageLoader;
import org.example.proj.cookbook.models.Ingredient;
import org.example.proj.cookbook.models.Instruction;
import org.example.proj.cookbook.models.NodeType;
import org.example.proj.cookbook.models.Photo;
import org.example.proj.cookbook.ProxyPhoto;
import org.example.proj.cookbook.RealPhoto;
import org.example.proj.cookbook.models.Recipe;
import org.example.proj.cookbook.models.Timer;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

class RecipeViewBuilderTest {

    private static final class CountingImageLoader implements ImageLoader {
        private int calls;

        @Override
        public byte[] load(String imageUrl) {
            calls++;
            return ("image:" + imageUrl).getBytes(StandardCharsets.UTF_8);
        }

        int getCalls() {
            return calls;
        }
    }

    private Recipe sampleRecipe() {
        Recipe recipe = new Recipe("Pasta Carbonara", "Roman classic");

        Component component = new Component("Boil the pasta", "Boil", 1);
        component.add(new Instruction("Boil water", "Boil salted water", 1));
        component.add(new Ingredient("Flour", 250));
        component.add(new Timer("Rest", 300, "Rest the dough"));
        component.add(new Photo("Finished", "carbonara.jpg", "Finished dish"));

        recipe.add(component);
        return recipe;
    }

    @Test
    void buildsViewWithoutLoadingPhotos() {
        CountingImageLoader loader = new CountingImageLoader();

        RecipeView view = new RecipeViewBuilder().build(sampleRecipe(), loader);

        assertEquals("Pasta Carbonara", view.getName());
        assertEquals(1, view.getComponents().size());

        ComponentView component = view.getComponents().get(0);
        assertEquals(4, component.getItems().size());
        assertEquals(NodeType.INSTRUCTION, component.getItems().get(0).getNodeType());
        assertEquals(NodeType.INGREDIENT, component.getItems().get(1).getNodeType());
        assertEquals(NodeType.TIMER, component.getItems().get(2).getNodeType());
        assertEquals(NodeType.PHOTO, component.getItems().get(3).getNodeType());

        PhotoView photo = (PhotoView) component.getItems().get(3);
        assertEquals("carbonara.jpg", photo.getImageUrl());
        assertEquals("Finished dish", photo.getCaption());
        assertEquals(0, loader.getCalls());

        byte[] first = photo.loadImage();
        byte[] second = photo.loadImage();

        assertEquals(1, loader.getCalls());
        assertArrayEquals(first, second);
        assertEquals("image:carbonara.jpg", new String(first, StandardCharsets.UTF_8));
    }

    @Test
    void realPhotoLoadsEveryTimeWhileProxyCaches() {
        Photo photo = new Photo("Finished", "carbonara.jpg", "Finished dish");

        CountingImageLoader realLoader = new CountingImageLoader();
        RealPhoto realPhoto = new RealPhoto(photo, realLoader);
        realPhoto.loadImage();
        realPhoto.loadImage();
        assertEquals(2, realLoader.getCalls());

        CountingImageLoader proxyLoader = new CountingImageLoader();
        ProxyPhoto proxy = new ProxyPhoto(new RealPhoto(photo, proxyLoader));

        assertEquals("carbonara.jpg", proxy.getImageUrl());
        assertEquals("Finished dish", proxy.getCaption());
        assertEquals(0, proxyLoader.getCalls());

        proxy.loadImage();
        proxy.loadImage();
        assertEquals(1, proxyLoader.getCalls());
    }
}
