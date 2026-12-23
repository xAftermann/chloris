/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * The way to tell fire about a block, the game keeps it to itself.
 */
package woldan.chloris.mixin.fabric;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FireBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(FireBlock.class)
public interface FireBlockAccess {
    @Invoker("setFlammable")
    void chloris$burns(Block block, int spread, int speed);
}
