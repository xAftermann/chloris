/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * The dark, crumbly earth over worm soil.
 * In: the patches of a SoilMark. Out: one sheet per soil, a hair above it.
 * INVARIANT: the light of a patch is asked again only when the mark refreshes, not in every picture.
 * INVARIANT: never culled by the size of the mark, its patches reach over the whole chunk.
 */
package woldan.chloris.client;

import woldan.chloris.platform.client.SmallRenderer;
import java.util.List;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.phys.Vec3;
import woldan.chloris.entity.SoilMark;

public final class SoilMarkRenderer extends SmallRenderer<SoilMark> {
    private static final double SIGHT = 56.0;

    public SoilMarkRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public boolean shouldRender(SoilMark entity, Frustum frustum, double x, double y, double z) {
        return !entity.patches().isEmpty() && entity.distanceToSqr(x, entity.getY(), z) < SIGHT * SIGHT;
    }

    @Override
    protected Picture picture(SoilMark entity, float partial) {
        List<SoilMark.Mark> patches = entity.patches();
        if (entity.lights == null) {
            entity.lights = patches.stream().mapToInt(mark -> LevelRenderer.getLightColor(entity.level(), mark.above())).toArray();
        }
        int[] lights = entity.lights;
        Vec3 home = entity.position();
        return new Picture("worm_soil", false, pen -> {
            for (int i = 0; i < patches.size(); i++) {
                SoilMark.Mark mark = patches.get(i);
                pen.keep().light(lights[i]).move(mark.x() - home.x, mark.y() - home.y + 0.008, mark.z() - home.z);
                pen.turned(0, 0, 16, 16, 0, mark.turn()).back();
            }
        });
    }
}
