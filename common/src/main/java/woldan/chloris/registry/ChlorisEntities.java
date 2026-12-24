/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * Every entity of Chloris.
 * In: ChlorisRegistry. Out: the types, their attributes for the loader and a way to build an insect by its order.
 * INVARIANT: insects belong to MISC, so they never take a place from the animals and bats of the game. InsectLife counts them.
 */
package woldan.chloris.registry;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.UnaryOperator;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.level.Level;
import woldan.chloris.core.Insect;
import woldan.chloris.entity.ButterflyEntity;
import woldan.chloris.entity.EarthwormEntity;
import woldan.chloris.entity.FlyEntity;
import woldan.chloris.entity.InsectEntity;
import woldan.chloris.entity.MothEntity;
import woldan.chloris.entity.LaidTable;
import woldan.chloris.entity.SoilMark;
import woldan.chloris.entity.ThrownEarthworm;
import woldan.chloris.platform.ChlorisVersionBridge;

public final class ChlorisEntities {
    private static final Map<Insect.Order, ChlorisRegistry.Entry<EntityType<?>>> INSECTS = new EnumMap<>(Insect.Order.class);
    public static final Holder<EarthwormEntity> EARTHWORM = add("earthworm", EarthwormEntity::new, b -> b.sized(0.45F, 0.15F)
            .clientTrackingRange(4).updateInterval(20).noSave());
    public static final Holder<ThrownEarthworm> THROWN_EARTHWORM = add("thrown_earthworm", ThrownEarthworm::new, b -> b.sized(0.25F, 0.25F)
            .clientTrackingRange(4).updateInterval(10));
    public static final Holder<SoilMark> SOIL_MARK = add("soil_mark", SoilMark::new, b -> b.sized(0.1F, 0.1F)
            .clientTrackingRange(8).updateInterval(20).noSave().noSummon().fireImmune());

    public static final Holder<LaidTable> LAID_TABLE = add("laid_table", LaidTable::new, b -> b.sized(0.9F, 0.3F)
            .clientTrackingRange(4).updateInterval(20).noSummon().fireImmune());

    /** A type with its class, so nobody has to cast. */
    public static final class Holder<T extends Entity> {
        private final ChlorisRegistry.Entry<EntityType<?>> entry;

        private Holder(ChlorisRegistry.Entry<EntityType<?>> entry) {
            this.entry = entry;
        }

        @SuppressWarnings("unchecked")
        public EntityType<T> get() {
            return (EntityType<T>) entry.get();
        }
    }

    static {
        INSECTS.put(Insect.Order.FLY, add("fly", FlyEntity::new, b -> b.sized(0.25F, 0.2F).clientTrackingRange(4).updateInterval(2)).entry);
        INSECTS.put(Insect.Order.BUTTERFLY, add("butterfly", ButterflyEntity::new, b -> b.sized(0.35F, 0.3F).clientTrackingRange(4)
                .updateInterval(2)).entry);
        INSECTS.put(Insect.Order.MOTH, add("moth", MothEntity::new, b -> b.sized(0.35F, 0.3F).clientTrackingRange(4).updateInterval(2)).entry);
    }

    private ChlorisEntities() {
    }

    private static <T extends Entity> Holder<T> add(String path, EntityType.EntityFactory<T> factory, UnaryOperator<EntityType.Builder<T>> looks) {
        return new Holder<>(ChlorisRegistry.<EntityType<?>>add(Registries.ENTITY_TYPE, path,
                key -> ChlorisVersionBridge.entity(key, looks.apply(EntityType.Builder.of(factory, MobCategory.MISC)))));
    }

    @SuppressWarnings("unchecked")
    public static EntityType<? extends InsectEntity> of(Insect.Order order) {
        return (EntityType<? extends InsectEntity>) INSECTS.get(order).get();
    }

    public static InsectEntity make(EntityType<? extends InsectEntity> type, Level level) {
        if (type == of(Insect.Order.FLY)) {
            return new FlyEntity((EntityType<? extends FlyEntity>) type, level);
        }
        return type == of(Insect.Order.MOTH) ? new MothEntity((EntityType<? extends MothEntity>) type, level)
                : new ButterflyEntity((EntityType<? extends ButterflyEntity>) type, level);
    }

    /** What the loader has to know before the first insect is born. */
    public static void attributes(BiConsumer<EntityType<? extends InsectEntity>, AttributeSupplier.Builder> sink) {
        for (Insect.Order order : Insect.Order.values()) {
            sink.accept(of(order), InsectEntity.attributes());
        }
    }

    /** Loads this class, its fields do the rest. */
    public static void add() {
    }
}
