/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * The start of the mod, the same on every loader.
 * In: the platform of the loader that runs. Out: a loaded common config and a filled ChlorisRegistry.
 * INVARIANT: start runs exactly once, before the loader asks for registry entries.
 * INVARIANT: nothing here may touch a client class, a dedicated server runs this code too.
 */
package woldan.chloris;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import woldan.chloris.core.ChlorisConfig;
import woldan.chloris.core.Flora;
import woldan.chloris.platform.ChlorisPlatform;
import woldan.chloris.registry.ChlorisBlocks;
import woldan.chloris.registry.ChlorisCrops;
import woldan.chloris.registry.ChlorisEffects;
import woldan.chloris.registry.ChlorisEntities;
import woldan.chloris.registry.ChlorisFoods;
import woldan.chloris.registry.ChlorisItems;
import woldan.chloris.registry.ChlorisRegistry;
import woldan.chloris.registry.ChlorisSounds;
import woldan.chloris.registry.ChlorisTabs;
import woldan.chloris.world.WildFloraFeature;

public final class Chloris {
    public static final String ID = "chloris";
    public static final Logger LOG = LoggerFactory.getLogger("Chloris");

    private static ChlorisPlatform platform;

    private Chloris() {
    }

    public static void start(ChlorisPlatform loader) {
        if (platform != null) {
            throw new IllegalStateException("Chloris was started twice");
        }
        platform = loader;
        LOG.info("{}: {}", ChlorisConfig.COMMON.fileName(), ChlorisConfig.COMMON.load(loader.configDir()));
        ChlorisSounds.add();
        ChlorisBlocks.add();
        ChlorisItems.add();
        ChlorisCrops.add();
        ChlorisFoods.add();
        ChlorisEffects.add();
        ChlorisEntities.add();
        WildFloraFeature.add();
        ChlorisTabs.add();
        LOG.info("Chloris on {}, {} entries to register", loader.name(), ChlorisRegistry.size());
    }

    /** Called once by the loader after all registries are filled, on the main thread. */
    public static void finish() {
        ChlorisBlocks.finish(platform);
        ChlorisCrops.finish(platform);
        ChlorisFoods.finish(platform);
        LOG.info("Chloris finished with {} plants", Flora.values().length);
    }

    public static ChlorisPlatform platform() {
        if (platform == null) {
            throw new IllegalStateException("Chloris has not started yet");
        }
        return platform;
    }
}
