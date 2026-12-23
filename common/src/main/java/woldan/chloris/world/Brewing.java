/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * What the brewing stand makes of the flowers of the night.
 * In: a water bottle and an ingredient. Out: the drink, or nothing for everything else.
 * INVARIANT: starts from water only, so no recipe of the game or of another mod is touched.
 */
package woldan.chloris.world;

import net.minecraft.world.item.ItemStack;
import woldan.chloris.core.Dish;
import woldan.chloris.core.Flora;
import woldan.chloris.platform.ChlorisVersionBridge;
import woldan.chloris.registry.ChlorisBlocks;
import woldan.chloris.registry.ChlorisFoods;

public final class Brewing {
    private Brewing() {
    }

    /** The drink an ingredient gives, null for none. */
    public static Dish drink(ItemStack ingredient) {
        if (ingredient.is(ChlorisBlocks.of(Flora.MOONBLOOM).asItem())) {
            return Dish.MOONBLOOM_NIGHT_ELIXIR;
        }
        return ingredient.is(ChlorisBlocks.of(Flora.STARLIGHT_DEWDROP).asItem()) ? Dish.STARLIGHT_DEW_TONIC : null;
    }

    /** What comes out, empty when the two do not go together. */
    public static ItemStack brew(ItemStack bottle, ItemStack ingredient) {
        Dish dish = drink(ingredient);
        return dish == null || !ChlorisVersionBridge.isWaterBottle(bottle) ? ItemStack.EMPTY : new ItemStack(ChlorisFoods.of(dish));
    }
}
