/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * ChlorisPlatform for Forge.
 * In: FML of Forge. Out: the answers common code asks for.
 * INVARIANT: isLoaded works while mods are still being built, ModList is there before the first mod class.
 */
package woldan.chloris.forge;

import java.nio.file.Path;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ComposterBlock;
import net.minecraft.world.level.block.FireBlock;
import net.minecraft.world.level.block.FlowerPotBlock;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.fml.loading.FMLPaths;
import woldan.chloris.platform.ChlorisPlatform;

final class ForgePlatform implements ChlorisPlatform {
    @Override
    public String name() {
        return "Forge";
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
        return FMLEnvironment.dist.isClient();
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
        //? if >=1.20.2
        ((FireBlock) Blocks.FIRE).setFlammable(block, spread, speed);
        //? else
        //~ // Private in this version, m_53444_ is setFlammable
        //~ try {
        //~     net.minecraftforge.fml.util.ObfuscationReflectionHelper.findMethod(FireBlock.class, "m_53444_", Block.class, int.class, int.class)
        //~             .invoke(Blocks.FIRE, block, spread, speed);
        //~ } catch (ReflectiveOperationException e) {
        //~     throw new IllegalStateException("Cannot make " + block + " flammable", e);
        //~ }
        //? end
    }

    @Override
    public void compost(Item item, float chance) {
        ComposterBlock.COMPOSTABLES.put(item, chance);
    }
}
