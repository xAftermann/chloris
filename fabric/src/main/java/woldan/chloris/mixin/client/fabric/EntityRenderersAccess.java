/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * The way to give an entity its renderer.
 */
package woldan.chloris.mixin.client.fabric;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(EntityRenderers.class)
public interface EntityRenderersAccess {
    @Invoker("register")
    static <T extends Entity> void chloris$add(EntityType<? extends T> type, EntityRendererProvider<T> renderer) {
        throw new AssertionError();
    }
}
