/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * The creative tab of Chloris.
 * In: ChlorisRegistry.items(). Out: one tab, chloris:garden, with all of them.
 * INVARIANT: the tab has no list of its own, an item is in it because it was registered through ChlorisRegistry.
 */
package woldan.chloris.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import woldan.chloris.Chloris;
import woldan.chloris.core.Flora;

public final class ChlorisTabs {
    public static final ChlorisRegistry.Entry<CreativeModeTab> GARDEN = ChlorisRegistry.add(Registries.CREATIVE_MODE_TAB,
            "garden", key -> Chloris.platform().tab()
                    .title(Component.translatable("itemGroup.chloris.garden"))
                    .icon(() -> new ItemStack(ChlorisBlocks.of(Flora.VENUS_FLYTRAP)))
                    .displayItems((parameters, output) -> ChlorisRegistry.items().forEach(item -> output.accept(item.get())))
                    .build());

    private ChlorisTabs() {
    }

    /** Loads this class, its field does the rest. */
    public static void add() {
    }
}
