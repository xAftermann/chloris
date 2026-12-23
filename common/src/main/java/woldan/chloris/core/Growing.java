/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * Something that wild growth can put into the world, a plant of Flora or a Crop.
 * In: nothing. Out: the path of its block.
 * INVARIANT: only Flora and Crop implement it, world/WildFloraFeature knows the blocks of both.
 */
package woldan.chloris.core;

public interface Growing {
    /** The path of the block. */
    String blockPath();
}
