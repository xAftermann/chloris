/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * The client entry point of Fabric and Quilt, runs after ChlorisFabric.
 * In: the call of the loader. Out: a started ChlorisClient.
 * INVARIANT: listed under "client" in both metadata files, a dedicated server never loads it.
 */
package woldan.chloris.fabric;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
//? if >=1.21.6
import net.fabricmc.fabric.api.client.rendering.v1.BlockRenderLayerMap;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
//? else
//~ import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
//~ import net.minecraft.client.renderer.RenderType;
//? end
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Block;
import woldan.chloris.client.ChlorisClient;
import woldan.chloris.core.Crop;
import woldan.chloris.core.Flora;
import woldan.chloris.registry.ChlorisBlocks;
import woldan.chloris.registry.ChlorisCrops;

public final class ChlorisFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ChlorisClient.start();
        ChlorisClient.renderers(new ChlorisClient.Renderers() {
            @Override
            public <T extends Entity> void add(EntityType<? extends T> type, EntityRendererProvider<T> renderer) {
                EntityRendererRegistry.register(type, renderer);
            }
        });
        layer(ChlorisBlocks.INSECT_JAR.get(), false);
        for (Crop crop : Crop.values()) {
            layer(ChlorisCrops.block(crop), false);
        }
        // Forge and NeoForge read this from render_type in the model files
        for (Flora flora : Flora.values()) {
            layer(ChlorisBlocks.of(flora), flora == Flora.GHOST_ORCHID);
            if (flora.potted()) {
                layer(ChlorisBlocks.pot(flora), flora == Flora.GHOST_ORCHID);
            }
        }
    }

    private static void layer(Block block, boolean glassy) {
        //? if >=1.21.6
        BlockRenderLayerMap.putBlock(block, glassy ? ChunkSectionLayer.TRIPWIRE : ChunkSectionLayer.CUTOUT);
        //? else
        //~ BlockRenderLayerMap.INSTANCE.putBlock(block, glassy ? RenderType.tripwire() : RenderType.cutout());
        //? end
    }
}
