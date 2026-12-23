/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * The list of blocks that are not drawn as full cubes.
 */
package woldan.chloris.mixin.client.fabric;

import java.util.Map;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.world.level.block.Block;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
//? if >=1.21.6
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
//? else
//~ import net.minecraft.client.renderer.RenderType;
//? end

@Mixin(ItemBlockRenderTypes.class)
public interface BlockLayersAccess {
    @Accessor("TYPE_BY_BLOCK")
    //? if >=1.21.6
    static Map<Block, ChunkSectionLayer> chloris$layers() {
    //? else
    //~ static Map<Block, RenderType> chloris$layers() {
    //? end
        throw new AssertionError();
    }
}
