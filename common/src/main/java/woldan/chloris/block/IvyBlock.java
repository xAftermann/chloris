/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * Flowering ivy, a vine with white stars that climbs walls and trees.
 * In: nothing beyond the vine of the game. Out: the same block with an own look.
 * INVARIANT: it behaves like the vine, growth and climbing included, so vine rules of other mods and shears fit.
 */
package woldan.chloris.block;

import net.minecraft.world.level.block.VineBlock;

public final class IvyBlock extends VineBlock {
    public IvyBlock(Properties properties) {
        super(properties);
    }
}
