/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * How a food comes to the table, the way it is done at a Turkish one.
 * In: the path of an item and its style. Out: fork, spoon, bread, bare hand, tea glass, coffee cup or copper cup.
 * INVARIANT: works from names alone like BiteStyle, so food of any mod finds its place.
 * INVARIANT: the last word that is known decides: a chicken sandwich is a sandwich and a beetroot soup a soup.
 */
package woldan.chloris.core;

import java.util.HashMap;
import java.util.Map;

public enum Serving {
    /** Held in the hand and bitten. */
    HAND,
    /** A plate and a fork. */
    FORK,
    /** A deep bowl and a fork. */
    FORK_BOWL,
    /** A deep bowl and a spoon. */
    SPOON,
    /** A deep bowl, wiped out with a piece of bread. */
    BREAD,
    /** A copper pan, eaten with bread as well. */
    PAN,
    /** The slim waisted glass on its saucer. */
    GLASS,
    /** A small cup on its saucer. */
    CUP,
    /** A beaten copper cup for cold drinks, without a saucer. */
    COPPER;

    /** Three calm mouthfuls, a fork needs its time from the plate to the mouth. */
    private static final double[] CALM = {0.36, 0.62, 0.88};
    private static final Map<String, Serving> FOOD = new HashMap<>();
    private static final Map<String, Serving> DRINKS = new HashMap<>();

    static {
        put(FOOD, HAND, "sandwich burger hamburger cheeseburger hotdog wrap durum doner lahmacun pizza pide gozleme simit pogaca acma bread ekmek toast tost "
                + "bruschetta baguette roll bun croissant brioche bagel cookie cookies shortbread biscuit cracker macaron macarons cupcake muffin donut doughnut "
                + "apple carrot berry berries grape grapes cherry cherries plum peach apricot banana date dates chorus beetroot kelp petals candy candied violets "
                + "chocolate lokum chips fries popcorn nuts walnut hazelnut pistachio corn taco flesh eye jerky pickle cheese");
        put(FOOD, FORK, "steak beef pork porkchop mutton chicken rabbit cod salmon fish meat lamb venison bacon ham sausage roast turkey duck shrimp squid "
                + "kofte kebab kebap iskender adana sis tantuni sucuk pastirma dolma sarma borek omelette omelet egg eggs lasagna schnitzel cutlet fillet "
                + "platter plate cake pie tart tartlet pancake pancakes waffle waffles crumble brownie cheesecake baklava kunefe kadayif revani tulumba "
                + "melon watermelon pineapple mango kiwi pear figs potato potatoes tofu dumpling dumplings");
        put(FOOD, FORK_BOWL, "salad salata pasta spaghetti noodles noodle makarna eriste kisir piyaz");
        put(FOOD, SPOON, "soup stew broth chowder corba porridge oatmeal curry chili ramen risotto rice pilav bulgur beans fasulye nohut custard pudding "
                + "muhallebi sutlac kazandibi asure sorbet yogurt yoghurt cacik jelly mousse dondurma cream cereal lentil mercimek tarhana goulash guvec manti bowl");
        put(FOOD, BREAD, "hummus humus ezme haydari dip fondue tahini pekmez kaymak");
        put(FOOD, PAN, "menemen muhlama kuymak shakshuka sahan");
        put(DRINKS, GLASS, "tea chai cay infusion ihlamur adacayi rosehip kusburnu");
        put(DRINKS, CUP, "coffee kahve espresso latte cappuccino mocha cocoa kakao salep sahlep");
        put(DRINKS, COPPER, "ayran kefir serbet sherbet limonata lemonade");
    }

    private static void put(Map<String, Serving> map, Serving serving, String words) {
        for (String word : words.split(" ")) {
            map.put(word, serving);
        }
    }

    private static Serving find(Map<String, Serving> map, String path) {
        String[] parts = path.split("[_/]");
        for (int i = parts.length - 1; i >= 0; i--) {
            Serving exact = map.get(parts[i]);
            if (exact != null) {
                return exact;
            }
            // "cheesecake" ends with a cake, the longest ending wins. Short words must stand alone
            String best = "";
            for (String word : map.keySet()) {
                if (word.length() > 3 && word.length() > best.length() && parts[i].endsWith(word)) {
                    best = word;
                }
            }
            if (!best.isEmpty()) {
                return map.get(best);
            }
        }
        return null;
    }

    /** Null for drinks that stay in the hand as they are, like bottles. */
    public static Serving of(String path, BiteStyle style) {
        if (style == BiteStyle.HOT_DRINK_TEA) {
            return find(DRINKS, path);
        }
        Serving found = find(FOOD, path);
        if (found != null) {
            return found;
        }
        return switch (style) {
            case SOUP_BOWL -> SPOON;
            case SOFT_PASTRY -> FORK;
            default -> HAND;
        };
    }

    /** Whether something goes back and forth between the dish and the mouth. */
    public boolean tool() {
        return this == FORK || this == FORK_BOWL || this == SPOON || bread();
    }

    /** Whether a piece of bread takes the place of fork and spoon. */
    public boolean bread() {
        return this == BREAD || this == PAN;
    }

    /** Whether it comes in a deep bowl. */
    public boolean deep() {
        return this == FORK_BOWL || this == SPOON || this == BREAD;
    }

    public boolean drink() {
        return this == GLASS || this == CUP || this == COPPER;
    }

    /** The moments of the mouthfuls, client/EatingEngine plays the sounds at the same ones. */
    public int bites(BiteStyle style) {
        return tool() ? CALM.length : style.bites();
    }

    public double moment(BiteStyle style, int bite) {
        return tool() ? CALM[bite] : style.moment(bite);
    }
}
