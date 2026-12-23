/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * The entry point of Fabric and Quilt for both sides.
 * In: the call of the loader, or of BuiltInRegistriesMixin. Out: everything of Chloris in the registries of the game.
 * The game locks its registries before the loader calls its mods. Fabric API opens them again and gives numbers to the
 * new block states. Without it BuiltInRegistriesMixin starts Chloris right before the lock, and the numbers are given here.
 * INVARIANT: the Quilt jar holds this very class, so only Fabric Loader may be used here, never Fabric API or QSL.
 * INVARIANT: with Fabric API everything runs from onInitialize, or it would not send our numbers to the players.
 */
package woldan.chloris.fabric;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import woldan.chloris.Chloris;
import woldan.chloris.platform.ChlorisVersionBridge;
import woldan.chloris.registry.ChlorisRegistry;

public final class ChlorisFabric implements ModInitializer {
    private static boolean started;
    private static volatile boolean ready;

    @Override
    public void onInitialize() {
        if (!started) {
            start(false);
        }
    }

    /** Called right before the game locks its registries. */
    public static void beforeLock() {
        if (!FabricLoader.getInstance().isModLoaded("fabric-registry-sync-v0")) {
            start(true);
        }
    }

    private static void start(boolean alone) {
        started = true;
        Chloris.start(new FabricPlatform());
        ChlorisRegistry.registries().forEach(key -> register(key, alone));
        Chloris.LOG.info("Chloris registered{}", alone ? " without Fabric API" : "");
        Chloris.finish();
        ready = true;
    }

    /** Whether every entry is in its registry. With Fabric API the game already asks for entities before that. */
    public static boolean ready() {
        return ready;
    }

    private static <T> void register(ResourceKey<? extends Registry<T>> key, boolean alone) {
        Registry<T> registry = ChlorisVersionBridge.registry(key);
        ChlorisRegistry.flush(key, (entry, value) -> {
            Registry.register(registry, entry, value);
            if (alone && value instanceof Block block) {
                for (BlockState state : block.getStateDefinition().getPossibleStates()) {
                    Block.BLOCK_STATE_REGISTRY.add(state);
                    state.initCache();
                }
            } else if (alone && value instanceof BlockItem item) {
                item.registerBlocks(Item.BY_BLOCK, item);
            }
        });
    }
}
