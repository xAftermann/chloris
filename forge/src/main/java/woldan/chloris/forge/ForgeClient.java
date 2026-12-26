/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * Hands the renderers and the settings of Chloris to Forge.
 * In: the event of the client. Out: one renderer per entity, a working config button in the mod list.
 * INVARIANT: only named behind isClient(), a dedicated server never loads this class.
 */
package woldan.chloris.forge;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.client.ConfigScreenHandler;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.fml.ModLoadingContext;
import woldan.chloris.client.ChlorisClient;
import woldan.chloris.platform.client.SettingsScreen;

final class ForgeClient {
    private ForgeClient() {
    }

    /** Has to be called while the mod is being built, only then Forge knows whose screen it is. */
    static void settings() {
        ModLoadingContext.get().registerExtensionPoint(ConfigScreenHandler.ConfigScreenFactory.class,
                () -> new ConfigScreenHandler.ConfigScreenFactory((game, before) -> SettingsScreen.open(before)));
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
