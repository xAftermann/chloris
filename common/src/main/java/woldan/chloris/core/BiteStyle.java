/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * The five ways to eat and drink, and which one fits an item.
 * In: the path of an item. Out: a style with the moments of its bites.
 * INVARIANT: works from names alone, so it is also right on a server without Chloris that sends no tags of ours.
 * INVARIANT: the moments rise from 0 to 1, client/EatingEngine plays one sound and one burst for each.
 */
package woldan.chloris.core;

import java.util.Locale;

public enum BiteStyle {
    CRUNCHY_SOLID(0.28, 0.46, 0.64, 0.82),
    SOFT_PASTRY(0.32, 0.57, 0.82),
    JUICY_FRUIT(0.25, 0.40, 0.55, 0.70, 0.85),
    HOT_DRINK_TEA(0.36, 0.58, 0.80),
    SOUP_BOWL(0.34, 0.58, 0.82);

    private static final String[] BOWLS = {"soup", "stew", "salad", "bowl", "porridge", "curry", "ramen", "broth", "chowder", "chili", "risotto"};
    private static final String[] PASTRIES = {"cake", "pie", "brioche", "macaron", "macarons", "pancake", "pancakes", "muffin", "donut", "doughnut",
            "pudding", "custard", "croissant", "waffle", "waffles", "brownie", "sorbet", "marshmallow"};
    private static final String[] FRUITS = {"berry", "berries", "melon", "fruit", "grape", "grapes", "peach", "orange", "fig", "figs", "cherry",
            "cherries", "mango", "tomato", "tomatoes", "plum", "lemon", "lime", "kiwi", "pear", "banana", "pineapple", "coconut", "apricot"};
    private static final String[] WARM = {"soup", "stew", "tea", "coffee", "chai", "cocoa", "broth", "ramen", "curry", "chowder", "chili"};

    private final double[] moments;

    BiteStyle(double... moments) {
        this.moments = moments;
    }

    /** How many bites or sips there are. */
    public int bites() {
        return moments.length;
    }

    /** When a bite lands, as a share of the whole time. */
    public double moment(int bite) {
        return moments[bite];
    }

    public boolean liquid() {
        return this == HOT_DRINK_TEA || this == SOUP_BOWL;
    }

    /** The name of its tag chloris:eating/... and of its line in chloris_client.json. */
    public String path() {
        return name().toLowerCase(Locale.ROOT);
    }

    /** The style of an item by the words in its path. */
    public static BiteStyle guess(String path, boolean drink) {
        if (drink) {
            return HOT_DRINK_TEA;
        }
        // The last word says what it is: a melon slice is a melon, a berry pie is a pie
        if (says(path, BOWLS)) {
            return SOUP_BOWL;
        } else if (says(path, PASTRIES)) {
            return SOFT_PASTRY;
        }
        return says(path, FRUITS) ? JUICY_FRUIT : CRUNCHY_SOLID;
    }

    /** Whether steam rises from it. */
    public static boolean warm(String path) {
        return says(path, WARM);
    }

    private static boolean says(String path, String[] words) {
        for (String part : path.split("[_/]")) {
            for (String word : words) {
                // "cheesecake" is a cake and "strawberry" a berry, but short words must stand alone
                if (part.equals(word) || word.length() > 3 && part.endsWith(word)) {
                    return true;
                }
            }
        }
        return false;
    }
}
