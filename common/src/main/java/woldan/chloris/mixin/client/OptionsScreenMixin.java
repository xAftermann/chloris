/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * Puts the way to the settings of Chloris into the options of the game.
 * In: the finished options screen. Out: one more button in its upper right corner.
 * INVARIANT: exactly one button. Since 1.21 the screen keeps its widgets when it comes back or changes its size, so it is only moved then.
 */
package woldan.chloris.mixin.client;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
//? if >=1.21
import net.minecraft.client.gui.screens.options.OptionsScreen;
//? else
//~ import net.minecraft.client.gui.screens.OptionsScreen;
//? end
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import woldan.chloris.platform.client.SettingsScreen;

@Mixin(OptionsScreen.class)
public abstract class OptionsScreenMixin extends Screen {
    @Unique
    private Button chloris$button;

    private OptionsScreenMixin(Component title) {
        super(title);
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void chloris$add(CallbackInfo info) {
        chloris$button = addRenderableWidget(SettingsScreen.button(this));
    }

    //? if >=1.21
    @Inject(method = "repositionElements", at = @At("TAIL"))
    private void chloris$move(CallbackInfo info) {
        if (chloris$button != null) {
            chloris$button.setX(SettingsScreen.corner(width));
        }
    }
    //? end
}
