/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * ChlorisPlatform for NeoForge.
 * In: FML of NeoForge. Out: the answers common code asks for.
 * INVARIANT: isLoaded works while mods are still being built, ModList is there before the first mod class.
 */
package woldan.chloris.neoforge;

import java.nio.file.Path;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FireBlock;
import net.minecraft.world.level.block.FlowerPotBlock;
import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.fml.loading.FMLPaths;
import woldan.chloris.platform.ChlorisPlatform;

final class NeoForgePlatform implements ChlorisPlatform {
    @Override
    public String name() {
        return "NeoForge";
    }

    @Override
    public Path configDir() {
        return FMLPaths.CONFIGDIR.get();
    }

    @Override
    public boolean isLoaded(String mod) {
        return ModList.get().isLoaded(mod);
    }

    @Override
    public boolean isClient() {
        //? if >=1.21.9
        return FMLEnvironment.getDist().isClient();
        //? else
        //~ return FMLEnvironment.dist.isClient();
        //? end
    }

    @Override
    public CreativeModeTab.Builder tab() {
        return CreativeModeTab.builder();
    }

    @Override
    public void pot(ResourceKey<Block> plant, Block pot) {
        //? if >=1.21.11
        ((FlowerPotBlock) Blocks.FLOWER_POT).addPlant(plant.identifier(), () -> pot);
        //? else
        //~ ((FlowerPotBlock) Blocks.FLOWER_POT).addPlant(plant.location(), () -> pot);
        //? end
    }

    @Override
    public void burns(Block block, int spread, int speed) {
        ((FireBlock) Blocks.FIRE).setFlammable(block, spread, speed);
    }

    @Override
    public void compost(Item item, float chance) {
        // NeoForge reads data/neoforge/data_maps/item/compostables.json instead
    }
}
