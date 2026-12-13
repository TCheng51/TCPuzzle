package com.example.tcpuzzle;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/** Pure logic for combining ingredients in the beaker (Level 1). */
public class MergeLogic {

    public static final int MAX_BEAKER_SIZE = 4;

    /**
     * Tries to merge the current beaker contents into a new ingredient.
     *
     * @return the merged ingredient (for example "Coffee Milk" or the final
     *         recipe result such as "Latte"), or null when the ingredients do
     *         not combine well.
     */
    public static String attemptMerge(List<String> beakerContents, Recipe recipe) {
        List<String> beakerCopy = new ArrayList<>(beakerContents);
        List<String> recipeIngredients = new ArrayList<>(Arrays.asList(recipe.getIngredients()));

        Collections.sort(beakerCopy);
        Collections.sort(recipeIngredients);

        if (Objects.equals(beakerCopy, recipeIngredients)) {
            return recipe.getResult();
        }

        // Special case for Latte (needs intermediate step)
        if (Objects.equals(recipe.getResult(), "Latte")) {
            if (beakerContents.size() == 2) {
                boolean hasMilk = beakerContents.contains("Milk");
                boolean hasCoffee = beakerContents.contains("Coffee");
                boolean hasCoffeeMilk = beakerContents.contains("Coffee Milk");

                if (hasMilk && hasCoffee) {
                    // First step: Milk + Coffee = Coffee Milk
                    beakerContents.clear();
                    beakerContents.add("Coffee Milk");
                    beakerContents.add("Coffee"); // Add extra coffee for next step
                    return "Coffee Milk";
                } else if (hasCoffeeMilk && hasCoffee) {
                    return "Latte";
                }
            }
        }

        return null;
    }
}
