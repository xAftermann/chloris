/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * The entry point of NeoForge for both sides.
 * In: the mod event bus. Out: everything of Chloris in the registries of the game, a started ChlorisClient in the client.
 * INVARIANT: ChlorisClient is only named behind isClient(), otherwise a dedicated server would load client classes.
 */
package woldan.chloris.neoforge;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.RegisterEvent;
import woldan.chloris.Chloris;
import woldan.chloris.client.ChlorisClient;
import woldan.chloris.registry.ChlorisEntities;
import woldan.chloris.registry.ChlorisRegistry;

@Mod(Chloris.ID)
public final class ChlorisNeoForge {
    public ChlorisNeoForge(IEventBus bus) {
        Chloris.start(new NeoForgePlatform());
        bus.addListener(ChlorisNeoForge::register);
        bus.addListener((FMLCommonSetupEvent event) -> event.enqueueWork(Chloris::finish));
        bus.addListener(ChlorisNeoForge::attributes);
        if (Chloris.platform().isClient()) {
            ChlorisClient.start();
            NeoForgeClient.settings();
            bus.addListener(NeoForgeClient::renderers);
        }
    }

    private static void attributes(EntityAttributeCreationEvent event) {
        ChlorisEntities.attributes((type, builder) -> event.put(type, builder.build()));
    }

    private static void register(RegisterEvent event) {
        ChlorisRegistry.registries().stream().filter(event.getRegistryKey()::equals).forEach(key -> hand(event, key));
        if (event.getRegistryKey().equals(Registries.CREATIVE_MODE_TAB)) {
            Chloris.LOG.info("Chloris registered");
        }
    }

    private static <T> void hand(RegisterEvent event, ResourceKey<? extends Registry<T>> key) {
        event.register(key, helper -> ChlorisRegistry.flush(key, helper::register));
    }
}
