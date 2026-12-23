/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * Finds worms while tilling.
 * In: a hoe that was used on a block. Out: a call when that made farmland.
 * INVARIANT: a hoe on finished farmland does nothing in the game, so it cannot dig for worms twice.
 */
package woldan.chloris.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Blocks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import woldan.chloris.world.WormSoil;

@Mixin(HoeItem.class)
public abstract class HoeItemMixin {
    @Inject(method = "useOn", at = @At("RETURN"))
    private void chloris$tilled(UseOnContext context, CallbackInfoReturnable<InteractionResult> info) {
        if (context.getLevel() instanceof ServerLevel level && info.getReturnValue().consumesAction()
                && level.getBlockState(context.getClickedPos()).is(Blocks.FARMLAND)) {
            WormSoil.tilled(level, context.getClickedPos(), context.getItemInHand());
        }
    }
}
