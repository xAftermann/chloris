/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * Lets client/GuideLines write into the tooltip of an item.
 * In: the finished lines of the game. Out: the same lines with ours after the name.
 * INVARIANT: the list of the game is never changed, other mods may still hold it.
 */
package woldan.chloris.mixin.client;

import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
//? if >=1.20.5
import net.minecraft.world.item.Item;
//? end
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import woldan.chloris.client.GuideLines;

@Mixin(ItemStack.class)
public abstract class ItemStackMixin {
    @Inject(method = "getTooltipLines", at = @At("RETURN"), cancellable = true)
    //? if >=1.20.5
    private void chloris$guide(Item.TooltipContext context, Player player, TooltipFlag flag, CallbackInfoReturnable<List<Component>> info) {
    //? else
    //~ private void chloris$guide(Player player, TooltipFlag flag, CallbackInfoReturnable<List<Component>> info) {
    //? end
        List<Component> lines = info.getReturnValue();
        List<Component> more = GuideLines.with((ItemStack) (Object) this, player, lines);
        if (more != lines) {
            info.setReturnValue(more);
        }
    }
}
