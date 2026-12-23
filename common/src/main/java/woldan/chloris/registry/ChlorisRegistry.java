/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * The list of everything Chloris adds to the game, filled by common code and handed over when the loader is ready.
 * In: a path and a function that builds the entry. Out: an Entry that gives the object once it is registered.
 * Fabric and Quilt hand over everything at once in the order of registries(), Forge and NeoForge registry by registry.
 * INVARIANT: entries are built inside of flush, never earlier. Forge and NeoForge keep the registries locked until then.
 * INVARIANT: blocks come before items, so the item of a block can ask for its block.
 */
package woldan.chloris.registry;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import woldan.chloris.platform.ChlorisVersionBridge;

public final class ChlorisRegistry {
    private static final Map<ResourceKey<?>, Map<String, Entry<?>>> ENTRIES = new LinkedHashMap<>();
    private static final List<Entry<Item>> ITEMS = new ArrayList<>();

    static {
        ENTRIES.put(Registries.BLOCK, new LinkedHashMap<>());
        ENTRIES.put(Registries.ITEM, new LinkedHashMap<>());
    }

    private ChlorisRegistry() {
    }

    /** One thing in one registry. */
    public static final class Entry<T> implements Supplier<T> {
        private final ResourceKey<T> key;
        private final Function<ResourceKey<T>, ? extends T> factory;
        private T value;

        private Entry(ResourceKey<T> key, Function<ResourceKey<T>, ? extends T> factory) {
            this.key = key;
            this.factory = factory;
        }

        public ResourceKey<T> key() {
            return key;
        }

        @Override
        public T get() {
            if (value == null) {
                throw new IllegalStateException(key + " is not registered yet");
            }
            return value;
        }
    }

    /** Takes a finished entry into a registry of the game. */
    public interface Sink<T> {
        void register(ResourceKey<T> key, T value);
    }

    public static <T> Entry<T> add(ResourceKey<? extends Registry<T>> registry, String path,
            Function<ResourceKey<T>, ? extends T> factory) {
        Entry<T> entry = new Entry<>(ChlorisVersionBridge.key(registry, path), factory);
        if (ENTRIES.computeIfAbsent(registry, r -> new LinkedHashMap<>()).putIfAbsent(path, entry) != null) {
            throw new IllegalArgumentException(entry.key + " exists twice");
        }
        return entry;
    }

    /** An item that also shows up in the creative tab, in the order of these calls. */
    public static Entry<Item> item(String path, Function<Item.Properties, ? extends Item> factory) {
        Entry<Item> entry = add(Registries.ITEM, path, key -> factory.apply(ChlorisVersionBridge.item(key)));
        ITEMS.add(entry);
        return entry;
    }

    /** A block without an item, such as a potted flower. */
    public static Entry<Block> block(String path, Supplier<BlockBehaviour.Properties> properties,
            Function<BlockBehaviour.Properties, ? extends Block> factory) {
        return add(Registries.BLOCK, path, key -> factory.apply(ChlorisVersionBridge.block(key, properties.get())));
    }

    /** The item of a block, with the same path and in the creative tab. */
    public static Entry<Item> blockItem(Entry<Block> block, BiFunction<Block, Item.Properties, ? extends BlockItem> factory,
            UnaryOperator<Item.Properties> extra) {
        Entry<Item> entry = add(Registries.ITEM, ChlorisVersionBridge.path(block.key),
                key -> factory.apply(block.get(), extra.apply(ChlorisVersionBridge.blockItem(key))));
        ITEMS.add(entry);
        return entry;
    }

    /** Builds all entries of one registry and gives them to the loader. Does nothing for registries without entries. */
    @SuppressWarnings("unchecked")
    public static <T> void flush(ResourceKey<? extends Registry<T>> registry, Sink<T> sink) {
        for (Entry<?> waiting : ENTRIES.getOrDefault(registry, Collections.emptyMap()).values()) {
            Entry<T> entry = (Entry<T>) waiting;
            if (entry.value != null) {
                throw new IllegalStateException(entry.key + " was registered twice");
            }
            T value = entry.factory.apply(entry.key);
            sink.register(entry.key, value);
            entry.value = value;
        }
    }

    /** The registries with entries, blocks first and items second. */
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static Collection<ResourceKey<? extends Registry<Object>>> registries() {
        return (Collection) Collections.unmodifiableSet(ENTRIES.keySet());
    }

    /** Everything for the creative tab. */
    public static List<Entry<Item>> items() {
        return Collections.unmodifiableList(ITEMS);
    }

    public static int size() {
        return ENTRIES.values().stream().mapToInt(Map::size).sum();
    }
}
