package com.example.tcpuzzle;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

/**
 * Unit tests for the extracted merge logic (Level 1).
 */
public class MergeLogicTest {

    private final Recipe latte = new Recipe("Latte", new String[]{"Milk", "Coffee", "Coffee"}, "Milk + Coffee ×2");

    @Test
    public void latteNeedsTwoStepMerge() {
        List<String> beaker = new ArrayList<>();
        beaker.add("Milk");
        beaker.add("Coffee");
        String result = MergeLogic.attemptMerge(beaker, latte);
        assertEquals("Coffee Milk", result);
        assertEquals(2, beaker.size());
        assertEquals("Coffee Milk", beaker.get(0));
        assertEquals("Coffee", beaker.get(1));
    }

    @Test
    public void latteCompletesAfterCoffeeMilkAndCoffee() {
        List<String> beaker = new ArrayList<>();
        beaker.add("Coffee Milk");
        beaker.add("Coffee");
        String result = MergeLogic.attemptMerge(beaker, latte);
        assertEquals("Latte", result);
    }

    @Test
    public void unrelatedIngredientsDoNotMerge() {
        List<String> beaker = new ArrayList<>();
        beaker.add("Milk");
        beaker.add("Tea");
        Recipe sweetTea = new Recipe("Sweet Tea", new String[]{"Tea", "Sugar"}, "Tea + Sugar");
        assertNull(MergeLogic.attemptMerge(beaker, sweetTea));
    }

    @Test
    public void exactRecipeIngredientsMerge() {
        List<String> beaker = new ArrayList<>(Arrays.asList("Tea", "Sugar"));
        Recipe sweetTea = new Recipe("Sweet Tea", new String[]{"Tea", "Sugar"}, "Tea + Sugar");
        assertEquals("Sweet Tea", MergeLogic.attemptMerge(beaker, sweetTea));
    }
}
