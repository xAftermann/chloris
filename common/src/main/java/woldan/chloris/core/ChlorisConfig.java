/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * The two config files of Chloris: chloris_common.json for the world, chloris_client.json for the own screen.
 * In: the files, through ConfigFile. Out: one typed entry per setting.
 * INVARIANT: gameplay reads COMMON on the server side only, so the file of the server decides in multiplayer.
 * INVARIANT: CLIENT never changes anything another player or the server could notice.
 * INVARIANT: pairs of numbers that depend on each other are read through the methods at the end, which keep them in order.
 */
package woldan.chloris.core;

public final class ChlorisConfig {
    public static final ConfigFile COMMON = new ConfigFile("chloris_common");
    public static final ConfigFile CLIENT = new ConfigFile("chloris_client");

    private ChlorisConfig() {
    }

    /** How often plants grow in a new world, 1 is normal and 0 is never. */
    public static final class Worldgen {
        public static final ConfigFile.Number MEADOW = weight("meadow");
        public static final ConfigFile.Number FOREST = weight("forest");
        public static final ConfigFile.Number ALPINE = weight("alpine");
        public static final ConfigFile.Number ARID = weight("arid");
        public static final ConfigFile.Number AQUATIC = weight("aquatic");
        public static final ConfigFile.Number HANGING = weight("hanging");
        public static final ConfigFile.Number EXOTIC = weight("exotic");
        public static final ConfigFile.Number CARNIVOROUS = weight("carnivorous");
        public static final ConfigFile.Number CROPS = weight("crops");

        private static ConfigFile.Number weight(String name) {
            return COMMON.number("worldgen." + name, 1.0, 0.0, 4.0);
        }

        private Worldgen() {
        }
    }

    public static final class Worms {
        public static final ConfigFile.Flag ENABLED = COMMON.flag("worms.enabled", true);
        /** How many times faster plants grow on worm soil. */
        public static final ConfigFile.Number GROWTH = COMMON.number("worms.growthMultiplier", 2.5, 2.0, 3.0);
        public static final ConfigFile.Number MINUTES = COMMON.whole("worms.minutesPerWorm", 20, 1, 240);
        public static final ConfigFile.Number MAX_MINUTES = COMMON.whole("worms.maxMinutes", 60, 1, 720);
        public static final ConfigFile.Number BONUS_YIELD = COMMON.number("worms.bonusYieldChance", 0.15, 0.0, 1.0);
        public static final ConfigFile.Number TRUFFLE = COMMON.number("worms.truffleChance", 0.01, 0.0, 1.0);
        public static final ConfigFile.Number TILLING = COMMON.number("worms.tillingChance", 0.12, 0.0, 1.0);
        public static final ConfigFile.Flag RAIN = COMMON.flag("worms.surfaceInRain", true);

        private Worms() {
        }
    }

    public static final class Carnivorous {
        public static final ConfigFile.Number DIGEST_FROM = COMMON.whole("carnivorous.digestSecondsFrom", 60, 5, 1200);
        public static final ConfigFile.Number DIGEST_TO = COMMON.whole("carnivorous.digestSecondsTo", 90, 5, 1200);
        public static final ConfigFile.Number REST = COMMON.whole("carnivorous.restSeconds", 5, 0, 600);
        public static final ConfigFile.Flag NIBBLE = COMMON.flag("carnivorous.nibblePlayers", true);
        public static final ConfigFile.Number KNOCKBACK = COMMON.number("carnivorous.nibbleKnockback", 0.25, 0.0, 1.0);

        private Carnivorous() {
        }
    }

    public static final class Breeding {
        /** Chance of a hybrid when a pollinator links two flowers that fit. */
        public static final ConfigFile.Number HYBRID = COMMON.number("breeding.hybridChance", 0.05, 0.0, 1.0);
        public static final ConfigFile.Number SPREAD = COMMON.number("breeding.spreadChance", 0.10, 0.0, 1.0);

        private Breeding() {
        }
    }

    public static final class Insects {
        public static final ConfigFile.Flag ENABLED = COMMON.flag("insects.enabled", true);
        public static final ConfigFile.Number PER_PLAYER = COMMON.whole("insects.maxPerPlayer", 10, 0, 40);

        private Insects() {
        }
    }

    public static final class Table {
        /** Whether a meal in company gives the blessing of the table. */
        public static final ConfigFile.Flag SHARED = COMMON.flag("table.sharedBlessing", true);

        private Table() {
        }
    }

    public static final class Eating {
        public static final ConfigFile.Flag ENABLED = CLIENT.flag("eating.enabled", true);
        public static final ConfigFile.Number INTENSITY = CLIENT.number("eating.intensity", 1.0, 0.0, 1.5);
        public static final ConfigFile.Flag CHLORIS_FOOD = CLIENT.flag("eating.chlorisFood", true);
        public static final ConfigFile.Flag VANILLA_FOOD = CLIENT.flag("eating.vanillaFood", true);
        public static final ConfigFile.Flag MODDED_FOOD = CLIENT.flag("eating.moddedFood", true);
        public static final ConfigFile.Flag CRUNCHY_SOLID = CLIENT.flag("eating.crunchySolid", true);
        public static final ConfigFile.Flag SOFT_PASTRY = CLIENT.flag("eating.softPastry", true);
        public static final ConfigFile.Flag JUICY_FRUIT = CLIENT.flag("eating.juicyFruit", true);
        public static final ConfigFile.Flag HOT_DRINK_TEA = CLIENT.flag("eating.hotDrinkTea", true);
        public static final ConfigFile.Flag SOUP_BOWL = CLIENT.flag("eating.soupBowl", true);
        /** Plate, bowl, fork, spoon, bread and tea glass in front of the own player. Off gives the plain hand back. */
        public static final ConfigFile.Flag TABLE = CLIENT.flag("eating.turkishTable", true);
        /** The same dish in the hand before the first bite. Off shows the flat picture until the meal begins. */
        public static final ConfigFile.Flag CARRIED = CLIENT.flag("eating.carriedDish", true);
        public static final ConfigFile.Flag THIRD_PERSON = CLIENT.flag("eating.thirdPerson", true);
        /** Plates, forks and glasses in the hands of players seen from outside. Off shows the flat picture. */
        public static final ConfigFile.Flag OUTSIDE = CLIENT.flag("eating.outsideDish", true);
        /** 0 is off. The motion options of the game turn it off too. */
        public static final ConfigFile.Number CAMERA_NUDGE = CLIENT.number("eating.cameraNudge", 0.5, 0.0, 1.0);

        private Eating() {
        }

        /** Whether this way of eating has its own animation. */
        public static boolean on(BiteStyle style) {
            return ENABLED.get() && (switch (style) {
                case CRUNCHY_SOLID -> CRUNCHY_SOLID;
                case SOFT_PASTRY -> SOFT_PASTRY;
                case JUICY_FRUIT -> JUICY_FRUIT;
                case HOT_DRINK_TEA -> HOT_DRINK_TEA;
                case SOUP_BOWL -> SOUP_BOWL;
            }).get();
        }
    }

    public static final class Ambience {
        /** Pollen, steam, crumbs and juice, 0 is none. */
        public static final ConfigFile.Number PARTICLES = CLIENT.number("ambience.particleDensity", 1.0, 0.0, 2.0);
        public static final ConfigFile.Number SOUNDS = CLIENT.number("ambience.soundVolume", 1.0, 0.0, 1.0);

        private Ambience() {
        }

        /** So many grains take the place of one, roll goes from 0 to 1. */
        public static int grains(double roll) {
            double wanted = PARTICLES.get();
            int sure = (int) wanted;
            return sure + (roll < wanted - sure ? 1 : 0);
        }
    }

    /** What the game explains by itself, see core/Guide. */
    public static final class Hints {
        /** Lines below the name of an item: what it is for and where it grows. */
        public static final ConfigFile.Flag LINES = CLIENT.flag("guide.itemLines", true);
        /** The next step above the hotbar while somebody looks at a block of the kitchen. */
        public static final ConfigFile.Flag STEPS = CLIENT.flag("guide.nextStep", true);

        private Hints() {
        }
    }

    public static final class Updates {
        public static final ConfigFile.Flag ENABLED = CLIENT.flag("updates.enableUpdateChecker", true);

        private Updates() {
        }
    }

    /** The first entry of every group. A nested class only fills its file once it is loaded, this loads all of them. */
    @SuppressWarnings("unused")
    private static final Object[] GROUPS = {Worldgen.MEADOW, Worms.ENABLED, Carnivorous.DIGEST_FROM, Breeding.HYBRID,
            Insects.ENABLED, Table.SHARED, Eating.ENABLED, Ambience.PARTICLES, Hints.LINES, Updates.ENABLED};

    /** Ticks a trap digests, roll goes from 0 to 1. */
    public static int digestTicks(double roll) {
        int from = Carnivorous.DIGEST_FROM.asInt();
        int to = Math.max(from, Carnivorous.DIGEST_TO.asInt());
        return (int) Math.round((from + (to - from) * Math.min(1.0, Math.max(0.0, roll))) * 20.0);
    }

    /** The most ticks soil can stay fertile, never less than what one worm gives. */
    public static int fertileTicks() {
        return Math.max(Worms.MINUTES.asInt(), Worms.MAX_MINUTES.asInt()) * 1200;
    }
}
