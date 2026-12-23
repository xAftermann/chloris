/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * The entry point of Fabric and Quilt for both sides.
 * In: the call of the loader. Out: everything of Chloris in the registries of the game.
 * INVARIANT: the Quilt jar holds this very class, so only Fabric API may be used here, never QSL.
 */
package woldan.chloris.fabric;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.GenerationStep;
import woldan.chloris.Chloris;
import woldan.chloris.platform.ChlorisVersionBridge;
import woldan.chloris.registry.ChlorisEntities;
import woldan.chloris.registry.ChlorisRegistry;
import woldan.chloris.world.WildFloraFeature;

public final class ChlorisFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        Chloris.start(new FabricPlatform());
        ChlorisRegistry.registries().forEach(ChlorisFabric::register);
        Chloris.LOG.info("Chloris registered");
        Chloris.finish();
        ChlorisEntities.attributes(FabricDefaultAttributeRegistry::register);
        BiomeModifications.addFeature(BiomeSelectors.tag(ChlorisVersionBridge.tag(Registries.BIOME, "has_wild_flora")),
                GenerationStep.Decoration.VEGETAL_DECORATION, ChlorisVersionBridge.key(Registries.PLACED_FEATURE, WildFloraFeature.PATH));
    }

    private static <T> void register(ResourceKey<? extends Registry<T>> key) {
        Registry<T> registry = ChlorisVersionBridge.registry(key);
        ChlorisRegistry.flush(key, (entry, value) -> Registry.register(registry, entry, value));
    }
}
