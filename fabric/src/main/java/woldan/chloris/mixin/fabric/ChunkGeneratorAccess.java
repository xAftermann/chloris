/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * The order of all features of a dimension, which the game makes only once, and where it takes them from.
 */
package woldan.chloris.mixin.fabric;

import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.core.Holder;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeGenerationSettings;
import net.minecraft.world.level.biome.FeatureSorter;
import net.minecraft.world.level.chunk.ChunkGenerator;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ChunkGenerator.class)
public interface ChunkGeneratorAccess {
    @Accessor("generationSettingsGetter")
    Function<Holder<Biome>, BiomeGenerationSettings> chloris$settings();

    @Mutable
    @Accessor("generationSettingsGetter")
    void chloris$settings(Function<Holder<Biome>, BiomeGenerationSettings> settings);

    @Mutable
    @Accessor("featuresPerStep")
    void chloris$order(Supplier<List<FeatureSorter.StepFeatureData>> order);
}
