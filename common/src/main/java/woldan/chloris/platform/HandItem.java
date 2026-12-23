/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * An item that does something of its own when it is used, without the changing results of the game.
 * In: a click into the air or on a block. Out: used and placed, true when the item did something.
 * INVARIANT: both hooks run on both sides, changes to the world belong behind a check for ServerLevel.
 */
package woldan.chloris.platform;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
//? if <1.21.2
//~ import net.minecraft.world.InteractionResultHolder;
//? end

public class HandItem extends Item {
    public HandItem(Properties properties) {
        super(properties);
    }

    protected boolean used(Level level, Player player, InteractionHand hand, ItemStack stack) {
        return false;
    }

    protected boolean placed(UseOnContext context) {
        return false;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        return placed(context) ? InteractionResult.SUCCESS : super.useOn(context);
    }

    //? if >=1.21.2
    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        return used(level, player, hand, player.getItemInHand(hand)) ? InteractionResult.SUCCESS : super.use(level, player, hand);
    }
    //? else
    //~ @Override
    //~ public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
    //~     ItemStack stack = player.getItemInHand(hand);
    //~     return used(level, player, hand, stack) ? InteractionResultHolder.success(stack) : super.use(level, player, hand);
    //~ }
    //? end
}
