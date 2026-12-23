/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * The little that common code needs from its loader. Each loader folder has one class that implements it.
 * In: nothing. Out: places, facts about other mods, and builders the loaders make in their own way.
 * INVARIANT: no loader class may show up in a signature here, common has to compile against all of them.
 */
package woldan.chloris.platform;

import java.nio.file.Path;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

public interface ChlorisPlatform {
    /** Fabric, Quilt, NeoForge or Forge, for the log. */
    String name();

    /** The config folder of the game or server. */
    Path configDir();

    /** Whether a mod is there. Soft bridges to NeptuneAudio and NeptuneWater ask this first. */
    boolean isLoaded(String mod);

    /** Whether this is the game itself and no dedicated server. */
    boolean isClient();

    /** A tab that finds its own place, also when there are more tabs than one page holds. */
    CreativeModeTab.Builder tab();

    /** Tells the empty flower pot which plant turns it into which pot. */
    void pot(ResourceKey<Block> plant, Block pot);

    /** How easily fire jumps to a block and how fast it is gone. */
    void burns(Block block, int spread, int speed);

    /** Chance that the item raises a composter by one level. */
    void compost(Item item, float chance);
}
