package com.example.tcpuzzle;

/**
 * A single drink recipe: the final result and the ingredients needed to make it.
 */
public class Recipe {

    private final String result;
    private final String[] ingredients;
    private final String description;

    public Recipe(String result, String[] ingredients, String description) {
        this.result = result;
        this.ingredients = ingredients.clone();
        this.description = description;
    }

    public String getResult() {
        return result;
    }

    public String[] getIngredients() {
        return ingredients.clone();
    }

    public String getDescription() {
        return description;
    }
}
