/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * The item of every line in core/Dish and the cup the teas come in.
 * In: Dish. Out: entries in ChlorisRegistry, of() for the rest of the mod.
 * INVARIANT: a new dish is a line in Dish, a recipe and a picture in tools, nothing here.
 */
package woldan.chloris.registry;

import java.util.EnumMap;
import java.util.Map;
import net.minecraft.world.item.Item;
import woldan.chloris.core.Dish;
import woldan.chloris.platform.ChlorisPlatform;
import woldan.chloris.platform.ChlorisVersionBridge;
import woldan.chloris.platform.DishItem;

public final class ChlorisFoods {
    public static final ChlorisRegistry.Entry<Item> TEA_CUP = ChlorisRegistry.item("tea_cup", Item::new);
    private static final Map<Dish, ChlorisRegistry.Entry<Item>> DISHES = new EnumMap<>(Dish.class);

    private ChlorisFoods() {
    }

    public static void add() {
        for (Dish dish : Dish.values()) {
            DISHES.put(dish, ChlorisRegistry.item(dish.path, p -> new DishItem(dish,
                    ChlorisVersionBridge.food(dish.vessel == Dish.Vessel.NONE ? p : p.stacksTo(16), dish.nutrition, dish.saturation, dish.drink()))));
        }
    }

    public static Item of(Dish dish) {
        return DISHES.get(dish).get();
    }

    public static void finish(ChlorisPlatform platform) {
        for (Dish dish : Dish.values()) {
            if (dish.vessel == Dish.Vessel.NONE) {
                platform.compost(of(dish), dish.petals() ? 0.3F : 0.85F);
            }
        }
    }
}
