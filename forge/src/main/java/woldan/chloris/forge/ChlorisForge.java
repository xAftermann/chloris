/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * The entry point of Forge for both sides.
 * In: the mod event bus, a bus group since Forge 56 (Minecraft 1.21.6). Out: everything of Chloris in the registries of
 * the game, a started ChlorisClient in the client.
 * INVARIANT: ChlorisClient is only named behind isClient(), otherwise a dedicated server would load client classes.
 * INVARIANT: before 1.21 the constructor takes nothing, early Forge 47 builds cannot pass the context.
 */
package woldan.chloris.forge;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.RegisterEvent;
import woldan.chloris.Chloris;
import woldan.chloris.client.ChlorisClient;
import woldan.chloris.registry.ChlorisEntities;
import woldan.chloris.registry.ChlorisRegistry;

@Mod(Chloris.ID)
public final class ChlorisForge {
    //? if >=1.21
    public ChlorisForge(FMLJavaModLoadingContext context) {
    //? else
    //~ public ChlorisForge() {
    //? end
        Chloris.start(new ForgePlatform());
        //? if >=1.21.6
        RegisterEvent.getBus(context.getModBusGroup()).addListener(ChlorisForge::register);
        FMLCommonSetupEvent.getBus(context.getModBusGroup()).addListener(ChlorisForge::setup);
        EntityAttributeCreationEvent.getBus(context.getModBusGroup()).addListener(ChlorisForge::attributes);
        //? elif >=1.21
        //~ context.getModEventBus().addListener(ChlorisForge::register);
        //~ context.getModEventBus().addListener(ChlorisForge::setup);
        //~ context.getModEventBus().addListener(ChlorisForge::attributes);
        //? else
        //~ FMLJavaModLoadingContext.get().getModEventBus().addListener(ChlorisForge::register);
        //~ FMLJavaModLoadingContext.get().getModEventBus().addListener(ChlorisForge::setup);
        //~ FMLJavaModLoadingContext.get().getModEventBus().addListener(ChlorisForge::attributes);
        //? end
        if (Chloris.platform().isClient()) {
            ChlorisClient.start();
            ForgeClient.settings();
            //? if >=1.21.6
            EntityRenderersEvent.RegisterRenderers.getBus(context.getModBusGroup()).addListener(ForgeClient::renderers);
            //? elif >=1.21
            //~ context.getModEventBus().addListener(ForgeClient::renderers);
            //? else
            //~ FMLJavaModLoadingContext.get().getModEventBus().addListener(ForgeClient::renderers);
            //? end
        }
    }

    private static void attributes(EntityAttributeCreationEvent event) {
        ChlorisEntities.attributes((type, builder) -> event.put(type, builder.build()));
    }

    private static void setup(FMLCommonSetupEvent event) {
        event.enqueueWork(Chloris::finish);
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
