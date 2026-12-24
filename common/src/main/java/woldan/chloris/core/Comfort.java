/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * The five gentle effects of the kitchen.
 * In: nothing. Out: path, color and rhythm for registry/ChlorisEffects.
 * INVARIANT: none of them helps in a fight more than the first level of an effect of the game does.
 */
package woldan.chloris.core;

public enum Comfort {
    /** Heals half a heart now and then. */
    BOTANICAL_VITALITY("botanical_vitality", 0x6CC24A, 80),
    /** Keeps phantoms away and clears a dizzy head. */
    SOOTHING_CALM("soothing_calm", 0xA98BE0, 40),
    /** Plants around grow a little faster and a ripe crop gives more. */
    GREEN_THUMB("green_thumb", 0x3E9C46, 60),
    /** No frost gets through. */
    WARMING_COMFORT("warming_comfort", 0xF08A3C, 10),
    /** Fire goes out sooner. */
    COOLING_COMFORT("cooling_comfort", 0x6CD0E8, 20),
    /** Hunger comes slower. No dish gives it, only a meal with others at one table, see entity/LaidTable. */
    SHARED_TABLE("shared_table", 0xE8A83C, 40);

    /** Chance of one more fruit from a ripe crop with a green thumb. */
    public static final double BONUS = 0.25;

    public final String path;
    public final int color;
    /** Ticks between two times it does something. */
    public final int rhythm;

    Comfort(String path, int color, int rhythm) {
        this.path = path;
        this.color = color;
        this.rhythm = rhythm;
    }

    /** Whether the effect acts when so many ticks are left. */
    public boolean due(int left) {
        return left > 0 && left % rhythm == 0;
    }
}
