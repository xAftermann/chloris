/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * ChlorisPlatform for Fabric and Quilt.
 * In: Fabric Loader, which Quilt Loader imitates. Out: the answers common code asks for.
 * INVARIANT: Quilt is told apart by the mod quilt_loader, not by a second build.
 */
package woldan.chloris.fabric;

import java.nio.file.Path;
import net.fabricmc.api.EnvType;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ComposterBlock;
import woldan.chloris.mixin.fabric.FireBlockAccess;
import woldan.chloris.platform.ChlorisPlatform;

final class FabricPlatform implements ChlorisPlatform {
    @Override
    public String name() {
        return isLoaded("quilt_loader") ? "Quilt" : "Fabric";
    }

    @Override
    public Path configDir() {
        return FabricLoader.getInstance().getConfigDir();
    }

    @Override
    public boolean isLoaded(String mod) {
        return FabricLoader.getInstance().isModLoaded(mod);
    }

    @Override
    public boolean isClient() {
        return FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT;
    }

    @Override
    public CreativeModeTab.Builder tab() {
        // All places of the game are taken, so the tab sits left of the first one. Fabric API moves it to a page of its own
        return CreativeModeTab.builder(CreativeModeTab.Row.TOP, -1);
    }

    @Override
    public void pot(ResourceKey<Block> plant, Block pot) {
        // The constructor of the pot has already told the game
    }

    @Override
    public void burns(Block block, int spread, int speed) {
        ((FireBlockAccess) Blocks.FIRE).chloris$burns(block, spread, speed);
    }

    @Override
    public void compost(Item item, float chance) {
        ComposterBlock.COMPOSTABLES.put(item, chance);
    }
}
