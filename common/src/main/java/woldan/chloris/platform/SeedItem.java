/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * An item that plants a crop but carries its own name, a fruit or a seed.
 * In: the block of the crop. Out: an item that places it.
 * INVARIANT: named item.chloris.<path>. Before 1.21.2 that needs a class of its own, later the key decides it.
 */
package woldan.chloris.platform;

//? if >=1.21.2
import net.minecraft.world.item.BlockItem;
//? else
//~ import net.minecraft.world.item.ItemNameBlockItem;
//? end
import net.minecraft.world.level.block.Block;

//? if >=1.21.2
public final class SeedItem extends BlockItem {
//? else
//~ public final class SeedItem extends ItemNameBlockItem {
//? end
    public SeedItem(Block crop, Properties properties) {
        super(crop, properties);
    }
}
