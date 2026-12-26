/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * Hands the renderers and the settings of Chloris to NeoForge.
 * In: the event of the client. Out: one renderer per entity, a working config button in the mod list.
 * INVARIANT: only named behind isClient(), a dedicated server never loads this class.
 */
package woldan.chloris.neoforge;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.neoforged.fml.ModLoadingContext;
//? if <1.20.5
//~ import net.neoforged.neoforge.client.ConfigScreenHandler;
//? end
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
//? if >=1.20.5
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
//? end
import woldan.chloris.client.ChlorisClient;
import woldan.chloris.platform.client.SettingsScreen;

final class NeoForgeClient {
    private NeoForgeClient() {
    }

    /** Has to be called while the mod is being built, only then NeoForge knows whose screen it is. */
    static void settings() {
        //? if >=1.20.5
        ModLoadingContext.get().getActiveContainer().registerExtensionPoint(IConfigScreenFactory.class, (mod, before) -> SettingsScreen.open(before));
        //? else
        //~ ModLoadingContext.get().registerExtensionPoint(ConfigScreenHandler.ConfigScreenFactory.class,
        //~         () -> new ConfigScreenHandler.ConfigScreenFactory((game, before) -> SettingsScreen.open(before)));
        //? end
    }

    static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        ChlorisClient.renderers(new ChlorisClient.Renderers() {
            @Override
            public <T extends Entity> void add(EntityType<? extends T> type, EntityRendererProvider<T> renderer) {
                event.registerEntityRenderer(type, renderer);
            }
        });
    }
}
