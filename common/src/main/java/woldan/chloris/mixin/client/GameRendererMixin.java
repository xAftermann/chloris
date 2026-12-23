/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * Adds the small nod of the view to the bobbing of the game.
 * In: the matrix of the view. Out: the same matrix, turned by less than a degree.
 * INVARIANT: hangs on view bobbing, whoever switches that off gets no nod either.
 */
package woldan.chloris.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import woldan.chloris.client.EatingHand;

@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {
    @Inject(method = "bobView", at = @At("HEAD"))
    private void chloris$nod(PoseStack matrix, float partial, CallbackInfo info) {
        EatingHand.nod(matrix, partial);
    }
}
