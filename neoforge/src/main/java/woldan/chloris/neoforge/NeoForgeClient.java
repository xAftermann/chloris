/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * Hands the renderers of Chloris to NeoForge.
 * In: the event of the client. Out: one renderer per entity.
 * INVARIANT: only named behind isClient(), a dedicated server never loads this class.
 */
package woldan.chloris.neoforge;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import woldan.chloris.client.ChlorisClient;

final class NeoForgeClient {
    private NeoForgeClient() {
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
