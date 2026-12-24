/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * A dish or drink: food value from the game, effect and empty vessel from the table.
 * In: a line of core/Dish. Out: an item that is eaten or drunk like any other.
 * INVARIANT: the time it takes is the one of the game, so no server sees anything unusual.
 * INVARIANT: effects are only given on the server.
 */
package woldan.chloris.platform;

import net.minecraft.server.level.ServerLevel;
//? if <1.21.2
//~ import net.minecraft.sounds.SoundEvent;
//~ import net.minecraft.sounds.SoundEvents;
//~ import net.minecraft.world.item.UseAnim;
//? end
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import woldan.chloris.core.Dish;
import woldan.chloris.registry.ChlorisEffects;
import woldan.chloris.registry.ChlorisFoods;

public final class DishItem extends Item {
    private final Dish dish;

    public DishItem(Dish dish, Properties properties) {
        super(properties);
        this.dish = dish;
    }

    /** What the dish is served in, null for nothing. */
    public static Item vessel(Dish dish) {
        return switch (dish.vessel) {
            case NONE -> null;
            case CUP -> ChlorisFoods.TEA_CUP.get();
            case GLASS -> ChlorisFoods.TEA_GLASS.get();
            case BOTTLE -> Items.GLASS_BOTTLE;
            case BOWL -> Items.BOWL;
        };
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity user) {
        ItemStack left = super.finishUsingItem(stack, level, user);
        if (dish.comfort != null && level instanceof ServerLevel) {
            user.addEffect(ChlorisVersionBridge.effect(ChlorisEffects.of(dish.comfort), dish.seconds * 20));
        }
        Item vessel = vessel(dish);
        if (vessel == null || !(user instanceof Player player) || player.getAbilities().instabuild) {
            return left;
        }
        if (left.isEmpty()) {
            return new ItemStack(vessel);
        }
        if (level instanceof ServerLevel) {
            player.getInventory().placeItemBackInInventory(new ItemStack(vessel));
        }
        return left;
    }

    // Since 1.21.2 a component of the item says this, see ChlorisVersionBridge.food
    //? if <1.21.2
    //~ @Override
    //~ public UseAnim getUseAnimation(ItemStack stack) {
    //~     return dish.drink() ? UseAnim.DRINK : UseAnim.EAT;
    //~ }
    //~
    //~ @Override
    //~ public SoundEvent getEatingSound() {
    //~     return dish.drink() ? SoundEvents.GENERIC_DRINK : super.getEatingSound();
    //~ }
    //? end
}
