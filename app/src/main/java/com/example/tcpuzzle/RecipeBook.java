package com.example.tcpuzzle;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Holds the pool of recipes and picks a random one for Level 1. */
public class RecipeBook {

    private final List<Recipe> recipes;

    public RecipeBook() {
        List<Recipe> list = new ArrayList<>();
        list.add(new Recipe("Latte", new String[]{"Milk", "Coffee", "Coffee"}, "Milk + Coffee ×2"));
        list.add(new Recipe("Sweet Tea", new String[]{"Tea", "Sugar"}, "Tea + Sugar"));
        list.add(new Recipe("Hot Chocolate", new String[]{"Cocoa", "Milk"}, "Cocoa + Milk"));
        list.add(new Recipe("Coffee Milk", new String[]{"Coffee", "Milk"}, "Coffee + Milk"));
        list.add(new Recipe("Iced Coffee", new String[]{"Coffee", "Ice"}, "Coffee + Ice"));
        list.add(new Recipe("Hot Tea", new String[]{"Tea", "Water"}, "Tea + Water"));
        list.add(new Recipe("Chai Latte", new String[]{"Tea", "Milk", "Spice"}, "Tea + Milk + Spice"));
        list.add(new Recipe("Mocha", new String[]{"Coffee", "Cocoa", "Milk"}, "Coffee + Cocoa + Milk"));
        recipes = list;
    }

    public Recipe getRandomRecipe() {
        List<Recipe> copy = new ArrayList<>(recipes);
        Collections.shuffle(copy);
        return copy.get(0);
    }
}
