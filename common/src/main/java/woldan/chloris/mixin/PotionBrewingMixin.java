/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * Adds the drinks of the brewing stand.
 * In: the questions a brewing stand asks. Out: an answer when world/Brewing has one, the one of the game otherwise.
 * INVARIANT: the methods were static up to 1.20.4 and belong to an object since then, the rest is the same.
 */
package woldan.chloris.mixin;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.PotionBrewing;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import woldan.chloris.world.Brewing;

@Mixin(PotionBrewing.class)
public abstract class PotionBrewingMixin {
    //? if >=1.20.5
    @Inject(method = "isIngredient", at = @At("HEAD"), cancellable = true)
    private void chloris$knows(ItemStack ingredient, CallbackInfoReturnable<Boolean> info) {
        if (Brewing.drink(ingredient) != null) {
            info.setReturnValue(true);
        }
    }

    @Inject(method = "hasMix", at = @At("HEAD"), cancellable = true)
    private void chloris$fits(ItemStack bottle, ItemStack ingredient, CallbackInfoReturnable<Boolean> info) {
        if (!Brewing.brew(bottle, ingredient).isEmpty()) {
            info.setReturnValue(true);
        }
    }

    @Inject(method = "mix", at = @At("HEAD"), cancellable = true)
    private void chloris$brews(ItemStack ingredient, ItemStack bottle, CallbackInfoReturnable<ItemStack> info) {
        ItemStack drink = Brewing.brew(bottle, ingredient);
        if (!drink.isEmpty()) {
            info.setReturnValue(drink);
        }
    }
    //? else
    //~ @Inject(method = "isIngredient", at = @At("HEAD"), cancellable = true)
    //~ private static void chloris$knows(ItemStack ingredient, CallbackInfoReturnable<Boolean> info) {
    //~     if (Brewing.drink(ingredient) != null) {
    //~         info.setReturnValue(true);
    //~     }
    //~ }
    //~
    //~ @Inject(method = "hasMix", at = @At("HEAD"), cancellable = true)
    //~ private static void chloris$fits(ItemStack bottle, ItemStack ingredient, CallbackInfoReturnable<Boolean> info) {
    //~     if (!Brewing.brew(bottle, ingredient).isEmpty()) {
    //~         info.setReturnValue(true);
    //~     }
    //~ }
    //~
    //~ @Inject(method = "mix", at = @At("HEAD"), cancellable = true)
    //~ private static void chloris$brews(ItemStack ingredient, ItemStack bottle, CallbackInfoReturnable<ItemStack> info) {
    //~     ItemStack drink = Brewing.brew(bottle, ingredient);
    //~     if (!drink.isEmpty()) {
    //~         info.setReturnValue(drink);
    //~     }
    //~ }
    //? end
}
