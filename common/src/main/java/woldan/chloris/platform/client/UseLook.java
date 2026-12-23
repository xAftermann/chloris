/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * What an entity holds in its mouth right now, in the words of every version.
 * In: a living entity. Out: whether it eats or drinks, for how long and how far it is.
 * INVARIANT: reads only what the game already knows on the client, nothing is sent and no time is changed.
 */
package woldan.chloris.platform.client;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

public final class UseLook {
    private UseLook() {
    }

    /** EAT, DRINK or something else, the name is the same in every version. */
    public static String kind(ItemStack stack) {
        return stack.getUseAnimation().name();
    }

    public static int duration(ItemStack stack, LivingEntity user) {
        //? if >=1.20.5
        return stack.getUseDuration(user);
        //? else
        //~ return stack.getUseDuration();
        //? end
    }

    /** From 0 to 1, partial is the part of the tick that has passed. */
    public static double progress(LivingEntity user, ItemStack stack, float partial) {
        int whole = duration(stack, user);
        return whole <= 0 ? 0.0 : Math.min(1.0, Math.max(0.0, 1.0 - (user.getUseItemRemainingTicks() - partial + 1.0) / whole));
    }

    public static String namespace(ItemStack stack) {
        return BuiltInRegistries.ITEM.getKey(stack.getItem()).getNamespace();
    }

    public static String path(ItemStack stack) {
        return BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath();
    }
}
