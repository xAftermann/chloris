/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * The files in the jar as a pack of the game.
 * In: the side that asks, resources or data. Out: a pack that cannot be turned off.
 * INVARIANT: right above the pack of the game, so every resource pack of the player still wins.
 * INVARIANT: made without pack.mcmeta, one file cannot name the format of both sides.
 */
package woldan.chloris.fabric;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.PathPackResources;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.world.flag.FeatureFlagSet;
import woldan.chloris.Chloris;
//? if >=1.20.2
import net.minecraft.server.packs.repository.PackCompatibility;
//? end
//? if >=1.20.5
import java.util.Optional;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackSelectionConfig;
//? end
//? if <1.20.2
//~ import net.minecraft.SharedConstants;
//? end

public final class FabricPack {
    private FabricPack() {
    }

    /** Whether nobody else hands the files of mods to the game. */
    public static boolean needed() {
        FabricLoader loader = FabricLoader.getInstance();
        return !loader.isModLoaded("fabric-resource-loader-v0") && !loader.isModLoaded("fabric-resource-loader-v1");
    }

    public static Pack of(PackType side) {
        Path root = root(side);
        Component title = Component.literal("Chloris");
        // The game puts its own data pack anywhere, its own resource pack always at the bottom
        Pack.Position place = side == PackType.CLIENT_RESOURCES ? Pack.Position.BOTTOM : Pack.Position.TOP;
        //? if >=1.20.5
        return new Pack(new PackLocationInfo(Chloris.ID, title, PackSource.BUILT_IN, Optional.empty()),
                new PathPackResources.PathResourcesSupplier(root),
                new Pack.Metadata(title, PackCompatibility.COMPATIBLE, FeatureFlagSet.of(), List.of()),
                new PackSelectionConfig(true, place, false));
        //? elif >=1.20.2
        //~ return Pack.create(Chloris.ID, title, true, new PathPackResources.PathResourcesSupplier(root, true),
        //~         new Pack.Info(title, PackCompatibility.COMPATIBLE, FeatureFlagSet.of(), List.of()), place, false, PackSource.BUILT_IN);
        //? else
        //~ return Pack.create(Chloris.ID, title, true, id -> new PathPackResources(id, root, true),
        //~         new Pack.Info(title, SharedConstants.getCurrentVersion().getPackVersion(side), FeatureFlagSet.of()), side, place, false,
        //~         PackSource.BUILT_IN);
        //? end
    }

    /** The folder with assets or data in it. A jar has one root, a development run one for classes and one for files. */
    private static Path root(PackType side) {
        return FabricLoader.getInstance().getModContainer(Chloris.ID).orElseThrow().getRootPaths().stream()
                .filter(path -> Files.isDirectory(path.resolve(side.getDirectory()))).findFirst()
                .orElseThrow(() -> new IllegalStateException("The jar of Chloris has no " + side.getDirectory()));
    }
}
