/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * Where each picture lies on the one sheet that plates, glasses, cutlery and food are covered with.
 * In: nothing. Out: x, y, width and height in pixels of textures/entity/table.png.
 * INVARIANT: tools/tableart.py reads the lines of this table and draws every one of them, keep one tile per line.
 * INVARIANT: at least one empty pixel lies between two tiles.
 */
package woldan.chloris.core;

public enum Tile {
    /** The whole sheet, for drawings that are put together from others. */
    ALL(0, 0, 256, 256),
    /** Nothing but white, for things that only have a color. */
    WHITE(17, 217, 4, 4),

    // Tiles of Iznik: the first glaze is white, the second one cobalt
    RIM(33, 200, 32, 14),
    RIMBLUE(66, 200, 32, 14),
    WELL(0, 65, 47, 47),
    WELLBLUE(48, 65, 47, 47),
    BOWL(57, 113, 32, 32),
    BOWLBLUE(90, 113, 32, 32),
    INNER(61, 146, 32, 24),
    GROUND(222, 113, 31, 31),
    BRIM(111, 200, 24, 10),
    SAUCER(33, 146, 27, 27),
    CUP(100, 175, 24, 20),
    GLAZE(211, 175, 16, 16, true),

    // Metal
    COPPER(123, 113, 32, 32, true),
    ENGRAVED(186, 200, 32, 8),
    TIN(189, 113, 32, 32),
    STEEL(0, 200, 16, 16, true),
    GOLD(0, 217, 16, 4),

    // Glass and what is in it. The first one only has its lines, the second one can be seen through
    LINES(194, 65, 56, 36),
    CLEAR(137, 65, 56, 36),
    TEA(0, 113, 56, 32),
    TEATOP(50, 175, 24, 24),
    COFFEE(119, 146, 24, 24),
    FOAM(219, 146, 24, 24),

    // Bread
    CRUMB(144, 146, 24, 24, true),
    CRUST(219, 200, 24, 8),
    DOUGH(169, 146, 24, 24, true),
    SESAME(0, 146, 32, 28),

    // What lies on the plates. Pictures in gray take the color of the food
    BROTH(94, 146, 24, 24),
    SWIRL(156, 113, 32, 32),
    YOGHURT(75, 175, 24, 24, true),
    GRAINS(65, 0, 64, 64, true),
    EGGS(0, 0, 64, 64, true),
    SKIN(169, 175, 24, 16),
    PITA(96, 65, 40, 40),
    ROLL(125, 175, 18, 18),
    THREADS(179, 0, 48, 48, true),
    NOODLES(130, 0, 48, 48, true),
    MELT(161, 200, 24, 10),
    FLAKY(194, 175, 16, 16),
    LAYERS(136, 200, 24, 10),
    NUTS(228, 175, 16, 16, true),
    SPRINKLE(25, 175, 24, 24),
    PULP(0, 175, 24, 24, true),
    FIBRE(194, 146, 24, 24, true),
    CUT(144, 175, 24, 16, true),
    LEAF(99, 200, 11, 11),
    LEMON(17, 200, 15, 15),
    SUGAR(244, 200, 8, 8, true);

    /** Pixels along one side of the sheet. */
    public static final int SHEET = 256;
    public final int x;
    public final int y;
    public final int w;
    public final int h;
    /** The picture has no top and no end, so a surface shows as much of it as fits. All others are stretched over the whole surface. */
    public final boolean loose;

    Tile(int x, int y, int w, int h) {
        this(x, y, w, h, false);
    }

    Tile(int x, int y, int w, int h, boolean loose) {
        this.x = x;
        this.y = y;
        this.w = w;
        this.h = h;
        this.loose = loose;
    }
}
