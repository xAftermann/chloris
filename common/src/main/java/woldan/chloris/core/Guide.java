/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * What the game tells about a thing by itself: the lines below its name and the next step at a block.
 * In: the path of an item, or what a block holds. Out: keys of the language files and what goes into their gaps.
 * INVARIANT: every key begins with guide.chloris and stands in tools/guidedata.py, the asset checker compares both.
 * INVARIANT: no line names a number a server can change in its settings.
 */
package woldan.chloris.core;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public final class Guide {
    public enum Tone {
        /** What it is for. */
        NOTE,
        /** What it does to the one who eats it. */
        EFFECT,
        /** Where it grows. */
        PLACE,
        /** Something to do at a block, known after a few times. */
        STEP,
        /** What goes on in a block, always worth a line. */
        STATE
    }

    /** One line. Parts with a dot are keys too, all others are written as they stand. A list goes into a single gap. */
    public record Line(String key, Tone tone, boolean list, List<String> parts) {
        static Line of(String key, String... parts) {
            return new Line(key, Tone.NOTE, false, List.of(parts));
        }

        static Line step(String key) {
            return new Line(key, Tone.STEP, false, List.of());
        }

        static Line state(String key) {
            return new Line(key, Tone.STATE, false, List.of());
        }

        static Line state(String key, int left) {
            return new Line(key, Tone.STATE, false, List.of(String.valueOf(left)));
        }
    }

    /** Things with a text of their own, guide.chloris.item and their path. */
    private static final Set<String> TOLD = Set.of("blue_hydrangea", "pink_hydrangea", "white_hydrangea", "purple_wisteria", "white_wisteria",
            "pink_wisteria", "amber_lantern", "golden_lotus", "pink_water_lily", "gilded_lotus", "cattail", "four_leaf_clover", "prickly_pear",
            "moonbloom", "venus_flytrap", "pitcher_plant", "sundew", "giant_snap_bloom", "touch_me_not", "pollen_puff", "dew_bell", "earthworm",
            "garden_truffle", "sticky_dew_resin", "nutrient_dew", "pitcher_nectar", "fresh_dew", "bug_net", "insect_jar", "sofra", "stone_oven",
            "samovar", "cezve", "tea_glass", "tea_cup", "coffee_beans", "roasted_coffee", "tea_leaves", "lentils", "chickpeas", "sesame",
            "vanilla_pod");

    private Guide() {
    }

    // ---------------------------------------------------------------- items

    /** Everything worth knowing about the item with this path, empty for most of the kitchen. */
    public static List<Line> about(String path) {
        List<Line> lines = new ArrayList<>();
        if (TOLD.contains(path)) {
            lines.add(Line.of("guide.chloris.item." + path));
        } else if (path.startsWith("raw_")) {
            lines.add(Line.of("guide.chloris.raw"));
        }
        for (Insect insect : Insect.values()) {
            if (insect.path.equals(path)) {
                lines.add(Line.of("guide.chloris.insect"));
            }
        }
        for (Flora flora : Flora.values()) {
            if (flora.path.equals(path)) {
                family(lines, flora);
                wild(lines, flora);
            }
        }
        for (Crop crop : Crop.values()) {
            if (crop.seed.equals(path)) {
                lines.add(Line.of("guide.chloris.sow." + switch (crop.kind) {
                    case WATER -> "water";
                    case DESERT -> "desert";
                    default -> "field";
                }));
            }
            if (crop.seed.equals(path) || crop.fruit.equals(path)) {
                wild(lines, crop);
            }
        }
        Dish dish = Dish.of(path);
        if (dish != null && dish.comfort != null) {
            // The same words as below a potion
            lines.add(new Line("potion.withDuration", Tone.EFFECT, false,
                    List.of("effect.chloris." + dish.comfort.path, dish.seconds / 60 + ":" + (dish.seconds % 60 < 10 ? "0" : "") + dish.seconds % 60)));
            lines.add(Line.of("guide.chloris.effect." + dish.comfort.path));
        }
        return lines;
    }

    private static void family(List<Line> lines, Flora flora) {
        Flora[] family = Pollination.family(flora);
        if (family == null) {
            return;
        }
        if (family[2] == flora) {
            lines.add(Line.of("guide.chloris.hybrid", name(family[0]), name(family[1])));
        } else {
            lines.add(Line.of("guide.chloris.parent", name(family[0] == flora ? family[1] : family[0]), name(family[2])));
        }
    }

    private static String name(Flora flora) {
        return "block.chloris." + flora.path;
    }

    private static void wild(List<Line> lines, Growing plant) {
        List<String> places = WildFlora.ALL.stream().filter(wild -> wild.plant() == plant)
                .map(wild -> "guide.chloris.habitat." + wild.habitat().name().toLowerCase(Locale.ROOT)).distinct().toList();
        if (!places.isEmpty()) {
            lines.add(new Line("guide.chloris.wild", Tone.PLACE, true, places));
        }
    }

    // ---------------------------------------------------------------- blocks

    public static Line samovar(int fill) {
        return switch (fill) {
            case 0 -> Line.step("guide.chloris.step.samovar.water");
            case KitchenRules.SAMOVAR_WATER -> Line.step("guide.chloris.step.samovar.coal");
            case KitchenRules.SAMOVAR_FIRE -> Line.step("guide.chloris.step.samovar.leaves");
            case KitchenRules.SAMOVAR_DRAWS -> Line.state("guide.chloris.step.samovar.wait");
            default -> Line.state("guide.chloris.step.samovar.pour", KitchenRules.glasses(fill));
        };
    }

    public static Line cezve(int fill, boolean heated) {
        return switch (fill) {
            case 0 -> Line.step("guide.chloris.step.cezve.water");
            case KitchenRules.CEZVE_WATER -> Line.step("guide.chloris.step.cezve.coffee");
            case KitchenRules.CEZVE_COFFEE -> Line.state(heated ? "guide.chloris.step.cezve.wait" : "guide.chloris.step.cezve.cold");
            default -> Line.state("guide.chloris.step.cezve.pour", KitchenRules.cups(fill));
        };
    }

    /** raw and done say whether something of that kind lies inside. */
    public static Line oven(boolean lit, boolean raw, boolean done) {
        if (done) {
            return Line.state("guide.chloris.step.oven.take");
        } else if (!lit) {
            return Line.step("guide.chloris.step.oven.light");
        }
        return raw ? Line.state("guide.chloris.step.oven.wait") : Line.step("guide.chloris.step.oven.fill");
    }

    public static Line sofra(boolean laid) {
        return Line.step(laid ? "guide.chloris.step.sofra.eat" : "guide.chloris.step.sofra.serve");
    }

    /** A plant only speaks up when there is something to take from it, the giant one also says how hungry it is. */
    public static Line plant(Flora flora, int stage) {
        return switch (flora.kind) {
            case FLYTRAP -> stage > 0 ? Line.state("guide.chloris.step.flytrap.take") : null;
            case SUNDEW -> stage >= PlantRules.FULL ? Line.state("guide.chloris.step.sundew.take") : null;
            case PITCHER -> stage >= PlantRules.FULL ? Line.state("guide.chloris.step.pitcher.take") : null;
            case BELL -> stage > 0 ? Line.state("guide.chloris.step.dewbell.take") : null;
            case PRICKLY_PEAR -> stage >= 2 ? Line.state("guide.chloris.step.pricklypear.take") : null;
            case SNAP_BLOOM -> stage > PlantRules.FULL ? Line.state("guide.chloris.step.snapbloom.take")
                    : stage < PlantRules.FULL ? Line.state("guide.chloris.step.snapbloom.feed", PlantRules.FULL - stage) : null;
            default -> null;
        };
    }
}
