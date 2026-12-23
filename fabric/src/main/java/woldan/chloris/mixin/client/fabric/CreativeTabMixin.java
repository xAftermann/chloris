/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * The background of the tab of Chloris, which sits left of the window. Newer versions pick the first picture for it by themselves.
 */
package woldan.chloris.mixin.client.fabric;
//? only <1.20.2

import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.world.item.CreativeModeTab;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(CreativeModeInventoryScreen.class)
abstract class CreativeTabMixin {
    @Redirect(method = "renderTabButton", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/CreativeModeTab;column()I"))
    private int chloris$picture(CreativeModeTab tab) {
        return Math.max(0, tab.column());
    }
}
