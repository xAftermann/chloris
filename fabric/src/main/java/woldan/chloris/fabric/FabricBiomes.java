/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * Adds the wild plants to every biome with the tag chloris:has_wild_flora.
 * In: the registries of a world. Out: biomes with one more feature at the end of the plant step.
 * INVARIANT: every dimension sorts its features again afterwards. The game checks a saved world before its server exists and keeps
 * the order of that moment, a plant that is missing there ends the server at the first new chunk.
 * INVARIANT: always the last feature of its step. The game sorts features over all biomes and stops at two orders that do not agree.
 */
package woldan.chloris.fabric;

import com.google.common.base.Suppliers;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.stream.Collectors;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeGenerationSettings;
import net.minecraft.world.level.biome.FeatureSorter;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.FlatLevelSource;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import woldan.chloris.Chloris;
import woldan.chloris.mixin.fabric.BiomeFeaturesAccess;
import woldan.chloris.mixin.fabric.ChunkGeneratorAccess;
import woldan.chloris.platform.ChlorisVersionBridge;
import woldan.chloris.world.WildFloraFeature;

public final class FabricBiomes {
    private FabricBiomes() {
    }

    public static void plant(HolderLookup.Provider registries) {
        Holder<PlacedFeature> flora = registries.lookupOrThrow(Registries.PLACED_FEATURE)
                .getOrThrow(ChlorisVersionBridge.key(Registries.PLACED_FEATURE, WildFloraFeature.PATH));
        List<? extends Holder<Biome>> biomes = registries.lookupOrThrow(Registries.BIOME).listElements()
                .filter(biome -> biome.is(ChlorisVersionBridge.tag(Registries.BIOME, "has_wild_flora"))).toList();
        biomes.forEach(biome -> add(biome.value().getGenerationSettings(), flora));
        registries.lookupOrThrow(Registries.LEVEL_STEM).listElements().forEach(dimension -> sort(dimension.value().generator()));
        Chloris.LOG.info("Wild plants grow in {} biomes", biomes.size());
    }

    private static void add(BiomeGenerationSettings biome, Holder<PlacedFeature> flora) {
        int step = GenerationStep.Decoration.VEGETAL_DECORATION.ordinal();
        List<HolderSet<PlacedFeature>> steps = new ArrayList<>(biome.features());
        while (steps.size() <= step) {
            steps.add(HolderSet.direct(List.of()));
        }
        List<Holder<PlacedFeature>> plants = new ArrayList<>(steps.get(step).stream().toList());
        if (plants.contains(flora)) {
            return;
        }
        plants.add(flora);
        steps.set(step, HolderSet.direct(plants));
        List<HolderSet<PlacedFeature>> all = List.copyOf(steps);
        Set<PlacedFeature> set = all.stream().flatMap(HolderSet::stream).map(Holder::value).collect(Collectors.toUnmodifiableSet());
        BiomeFeaturesAccess access = (BiomeFeaturesAccess) biome;
        access.chloris$features(all);
        access.chloris$featureSet(() -> set);
    }

    private static void sort(ChunkGenerator generator) {
        ChunkGeneratorAccess access = (ChunkGeneratorAccess) generator;
        if (generator instanceof FlatLevelSource flat) {
            // A flat world keeps its own copy of the biome, that one is from before the plants too
            Map<Holder<Biome>, BiomeGenerationSettings> known = new ConcurrentHashMap<>();
            access.chloris$settings(biome -> known.computeIfAbsent(biome, flat.settings()::adjustGenerationSettings));
        }
        Function<Holder<Biome>, BiomeGenerationSettings> settings = access.chloris$settings();
        access.chloris$order(Suppliers.memoize(() -> FeatureSorter.buildFeaturesPerStep(
                List.copyOf(generator.getBiomeSource().possibleBiomes()), biome -> settings.apply(biome).features(), true)));
    }
}
