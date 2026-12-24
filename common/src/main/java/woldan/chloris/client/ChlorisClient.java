/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * The start of the client part, the same on every loader.
 * In: a started Chloris. Out: a loaded client config and the renderers of the entities.
 * INVARIANT: only the client entry points of the loaders call this, a dedicated server never loads this class.
 * INVARIANT: works on servers without Chloris, nothing here may send a packet.
 */
package woldan.chloris.client;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import woldan.chloris.Chloris;
import woldan.chloris.compat.Neighbors;
import woldan.chloris.core.ChlorisConfig;
import woldan.chloris.core.Insect;
import woldan.chloris.entity.EarthwormEntity;
import woldan.chloris.entity.InsectEntity;
import woldan.chloris.entity.LaidTable;
import woldan.chloris.entity.SoilMark;
import woldan.chloris.entity.ThrownEarthworm;
import woldan.chloris.registry.ChlorisEntities;

public final class ChlorisClient {
    private ChlorisClient() {
    }

    /** Takes the renderer of an entity, every loader has its own. */
    public interface Renderers {
        <T extends Entity> void add(EntityType<? extends T> type, EntityRendererProvider<T> renderer);
    }

    public static void renderers(Renderers sink) {
        for (Insect.Order order : Insect.Order.values()) {
            sink.<InsectEntity>add(ChlorisEntities.of(order), InsectRenderer::new);
        }
        sink.<EarthwormEntity>add(ChlorisEntities.EARTHWORM.get(), EarthwormRenderer::new);
        sink.<ThrownEarthworm>add(ChlorisEntities.THROWN_EARTHWORM.get(), ThrownItemRenderer::new);
        sink.<LaidTable>add(ChlorisEntities.LAID_TABLE.get(), LaidTableRenderer::new);
        sink.<SoilMark>add(ChlorisEntities.SOIL_MARK.get(), SoilMarkRenderer::new);
    }

    public static void start() {
        Chloris.LOG.info("{}: {}", ChlorisConfig.CLIENT.fileName(), ChlorisConfig.CLIENT.load(Chloris.platform().configDir()));
        Neighbors.log();
    }
}
