/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * The features of a biome, which the game makes only once.
 */
package woldan.chloris.mixin.fabric;

import java.util.List;
import java.util.Set;
import java.util.function.Supplier;
import net.minecraft.core.HolderSet;
import net.minecraft.world.level.biome.BiomeGenerationSettings;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(BiomeGenerationSettings.class)
public interface BiomeFeaturesAccess {
    @Mutable
    @Accessor("features")
    void chloris$features(List<HolderSet<PlacedFeature>> features);

    @Mutable
    @Accessor("featureSet")
    void chloris$featureSet(Supplier<Set<PlacedFeature>> features);
}
