/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * Health and speed of the insects. The list of the game cannot be added to, so its two questions are answered here.
 * INVARIANT: no answer before the insects are registered, Fabric API makes the game ask early.
 * INVARIANT: only types of Chloris are answered, all others go on to the game.
 */
package woldan.chloris.mixin.fabric;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.DefaultAttributes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import woldan.chloris.fabric.ChlorisFabric;
import woldan.chloris.registry.ChlorisEntities;

@Mixin(DefaultAttributes.class)
abstract class DefaultAttributesMixin {
    @Unique
    private static Map<EntityType<?>, AttributeSupplier> chloris$own;

    @Unique
    private static synchronized AttributeSupplier chloris$find(EntityType<?> type) {
        if (!ChlorisFabric.ready()) {
            return null;
        }
        if (chloris$own == null) {
            Map<EntityType<?>, AttributeSupplier> own = new HashMap<>();
            ChlorisEntities.attributes((insect, builder) -> own.put(insect, builder.build()));
            chloris$own = own;
        }
        return chloris$own.get(type);
    }

    @Inject(method = "getSupplier", at = @At("HEAD"), cancellable = true)
    private static void chloris$supplier(EntityType<? extends LivingEntity> type, CallbackInfoReturnable<AttributeSupplier> cir) {
        AttributeSupplier found = chloris$find(type);
        if (found != null) {
            cir.setReturnValue(found);
        }
    }

    @Inject(method = "hasSupplier", at = @At("HEAD"), cancellable = true)
    private static void chloris$has(EntityType<?> type, CallbackInfoReturnable<Boolean> cir) {
        if (chloris$find(type) != null) {
            cir.setReturnValue(true);
        }
    }
}
