/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * The items of Chloris that are no blocks.
 * In: nothing. Out: entries in ChlorisRegistry, in the order the creative tab shows them.
 * INVARIANT: every path here has a texture, a model, an items/ definition and a name in en_us and tr_tr.
 */
package woldan.chloris.registry;

import java.util.EnumMap;
import java.util.Map;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.BoneMealItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import woldan.chloris.core.Insect;
import woldan.chloris.item.BugNetItem;
import woldan.chloris.item.EarthwormItem;
import woldan.chloris.item.InsectItem;
import woldan.chloris.platform.ChlorisVersionBridge;

public final class ChlorisItems {
    /** Glue of the sundew, for glazes and in place of slime. */
    public static final ChlorisRegistry.Entry<Item> STICKY_DEW_RESIN = ChlorisRegistry.item("sticky_dew_resin", Item::new);
    /** What a flytrap leaves behind, works like bone meal. */
    public static final ChlorisRegistry.Entry<Item> NUTRIENT_DEW = ChlorisRegistry.item("nutrient_dew", BoneMealItem::new);
    public static final ChlorisRegistry.Entry<Item> PITCHER_NECTAR = bottle("pitcher_nectar");
    public static final ChlorisRegistry.Entry<Item> FRESH_DEW = bottle("fresh_dew");
    public static final ChlorisRegistry.Entry<Item> PRICKLY_PEAR_FRUIT = ChlorisRegistry.item("prickly_pear_fruit",
            p -> new Item(ChlorisVersionBridge.food(p, 3, 0.3F)));

    public static final ChlorisRegistry.Entry<Item> EARTHWORM = ChlorisRegistry.item("earthworm", EarthwormItem::new);
    /** A rare find in worm soil. */
    public static final ChlorisRegistry.Entry<Item> GARDEN_TRUFFLE = ChlorisRegistry.item("garden_truffle",
            p -> new Item(ChlorisVersionBridge.food(p, 2, 0.8F)));
    public static final ChlorisRegistry.Entry<Item> BUG_NET = ChlorisRegistry.item("bug_net", p -> new BugNetItem(p.durability(160)));
    private static final Map<Insect, ChlorisRegistry.Entry<Item>> INSECTS = new EnumMap<>(Insect.class);

    static {
        ChlorisRegistry.blockItem(ChlorisBlocks.INSECT_JAR, BlockItem::new, p -> p);
        for (Insect insect : Insect.values()) {
            INSECTS.put(insect, ChlorisRegistry.item(insect.path, p -> new InsectItem(insect, p)));
        }
    }

    private ChlorisItems() {
    }

    /** An ingredient that leaves its bottle behind. */
    private static ChlorisRegistry.Entry<Item> bottle(String path) {
        return ChlorisRegistry.item(path, p -> new Item(p.craftRemainder(Items.GLASS_BOTTLE).stacksTo(16)));
    }

    /** The item of a caught insect. */
    public static Item insect(Insect insect) {
        return INSECTS.get(insect).get();
    }

    /** Loads this class, its fields do the rest. */
    public static void add() {
    }
}
