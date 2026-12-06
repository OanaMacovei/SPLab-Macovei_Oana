package org.example.proj.cookbook;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PortionStrategyTest {

    @Test
    void scalesGramsForEachStrategyForAStandardTwoServingRecipe() {
        assertEquals(50.0, new SinglePortionsStrategy().scaleGrams(100, 2), 0.001);
        assertEquals(100.0, new StandardPortionsStrategy().scaleGrams(100, 2), 0.001);
        assertEquals(200.0, new CustomPortionsStrategy(4).scaleGrams(100, 2), 0.001);
    }

    @Test
    void usesTheRecipeBaseServingsAndRejectsInvalidPortions() {
        assertEquals(25.0, new SinglePortionsStrategy().scaleGrams(100, 4), 0.001);
        assertEquals(50.0, new StandardPortionsStrategy().scaleGrams(100, 4), 0.001);
        assertEquals(75.0, new CustomPortionsStrategy(3).scaleGrams(100, 4), 0.001);

        assertThrows(IllegalArgumentException.class, () -> new CustomPortionsStrategy(0));
    }
}
