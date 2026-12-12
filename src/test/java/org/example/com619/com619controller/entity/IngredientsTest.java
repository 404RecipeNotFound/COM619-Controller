package org.example.com619.com619controller.entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class IngredientsTest {

    @Test
    void ingredientsTest() {
        Ingredients ingredients = new Ingredients();
        assertNotNull(ingredients.getUuid());
        ingredients.setName("Cookie");
        assertEquals("Cookie", ingredients.getName());
        ingredients.setDescription("Cookie Description");
        assertEquals("Cookie Description", ingredients.getDescription());
    }
}
