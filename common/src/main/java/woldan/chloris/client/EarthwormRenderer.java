/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * A wriggling earthworm out of six rings, that sinks into the soil while it dives.
 * In: age and dive of the worm. Out: boxes of a Pen.
 * INVARIANT: the picture is textures/entity/earthworm.png, one ring per 2 pixels from the left, the saddle in the middle.
 */
package woldan.chloris.client;

import woldan.chloris.platform.client.SmallRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.util.Mth;
import woldan.chloris.core.WormRules;
import woldan.chloris.entity.EarthwormEntity;

public final class EarthwormRenderer extends SmallRenderer<EarthwormEntity> {
    private static final int RINGS = 7;

    public EarthwormRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected Picture picture(EarthwormEntity entity, float partial) {
        float age = entity.tickCount + partial;
        float yaw = entity.getYRot();
        double sunk = entity.diving() ? Mth.clamp((entity.dive + partial) / WormRules.DIVE_TICKS, 0.0F, 1.0F) : 0.0;
        double pace = entity.diving() ? 0.7 : 0.25;
        return new Picture("earthworm", false, pen -> {
            pen.turn('y', -yaw);
            for (int i = 0; i < RINGS; i++) {
                double wave = age * pace - i * 0.9;
                double x = Math.sin(wave) * 0.9;
                // The head goes first, the tail follows
                double y = Math.max(0.0, Math.sin(wave * 0.5 + 1.0)) * 0.5 - Math.max(0.0, sunk * 2.2 - i * 0.17) * 2.4;
                double z = (RINGS / 2.0 - i) * 1.25;
                double thick = i == 0 || i == RINGS - 1 ? 0.42 : i == 2 ? 0.66 : 0.55;
                pen.box(x - thick, y, z - 0.75, x + thick, y + thick * 2, z + 0.75, i * 2, 0);
            }
        });
    }
}
