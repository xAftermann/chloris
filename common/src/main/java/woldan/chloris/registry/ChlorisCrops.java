/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * Block, fruit and seed of every line in core/Crop.
 * In: Crop. Out: entries in ChlorisRegistry, block(), fruit() and seed() for the rest of the mod.
 * INVARIANT: a new crop is a line in Crop, this class only changes for a new kind of block.
 */
package woldan.chloris.registry;

import java.util.EnumMap;
import java.util.Map;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import woldan.chloris.block.CropPlant;
import woldan.chloris.block.LotusRootPlant;
import woldan.chloris.core.Crop;
import woldan.chloris.platform.ChlorisPlatform;
import woldan.chloris.platform.ChlorisVersionBridge;
import woldan.chloris.platform.SeedItem;

public final class ChlorisCrops {
    private static final Map<Crop, ChlorisRegistry.Entry<Block>> BLOCKS = new EnumMap<>(Crop.class);
    private static final Map<Crop, ChlorisRegistry.Entry<Item>> FRUITS = new EnumMap<>(Crop.class);
    private static final Map<Crop, ChlorisRegistry.Entry<Item>> SEEDS = new EnumMap<>(Crop.class);

    private ChlorisCrops() {
    }

    public static void add() {
        for (Crop crop : Crop.values()) {
            ChlorisRegistry.Entry<Block> block = ChlorisRegistry.block(crop.block, () -> ChlorisVersionBridge.plant().randomTicks()
                    .sound(crop.kind == Crop.Kind.WATER ? SoundType.WET_GRASS : crop.kind == Crop.Kind.FIELD ? SoundType.CROP : SoundType.SWEET_BERRY_BUSH),
                    p -> crop.kind == Crop.Kind.WATER ? new LotusRootPlant(crop, p) : new CropPlant(crop, p));
            BLOCKS.put(crop, block);
            FRUITS.put(crop, ChlorisRegistry.item(crop.fruit, p -> {
                Item.Properties food = crop.edible() ? ChlorisVersionBridge.food(p, crop.nutrition, crop.saturation) : p;
                return crop.sowsItself() ? new SeedItem(block.get(), food) : new Item(food);
            }));
            SEEDS.put(crop, crop.sowsItself() ? FRUITS.get(crop) : ChlorisRegistry.item(crop.seed, p -> new SeedItem(block.get(), p)));
        }
    }

    public static Block block(Crop crop) {
        return BLOCKS.get(crop).get();
    }

    public static Item fruit(Crop crop) {
        return FRUITS.get(crop).get();
    }

    public static Item seed(Crop crop) {
        return SEEDS.get(crop).get();
    }

    public static void finish(ChlorisPlatform platform) {
        for (Crop crop : Crop.values()) {
            platform.compost(fruit(crop), 0.65F);
            if (!crop.sowsItself()) {
                platform.compost(seed(crop), 0.3F);
            }
            if (crop.kind != Crop.Kind.WATER) {
                platform.burns(block(crop), 60, 100);
            }
        }
    }
}
