/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * Flies, butterflies and moths: a body, feelers and two beating wings.
 * In: variant, rest and age of the insect. Out: boxes and sheets of a Pen.
 * INVARIANT: one picture per insect (textures/entity/<path>.png): the left wing at 0,0 (8x12), the body at 8,6 (8x3), feelers at 11,0 (5x4).
 */
package woldan.chloris.client;

import woldan.chloris.platform.client.Pen;
import woldan.chloris.platform.client.SmallRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.util.Mth;
import woldan.chloris.core.Insect;
import woldan.chloris.entity.InsectEntity;

public final class InsectRenderer extends SmallRenderer<InsectEntity> {
    public InsectRenderer(EntityRendererProvider.Context context) {
        super(context);
        shadowRadius = 0.12F;
    }

    @Override
    protected Picture picture(InsectEntity entity, float partial) {
        Insect insect = entity.insect();
        float age = entity.tickCount + partial + entity.getId() * 7;
        float yaw = Mth.rotLerp(partial, entity.yBodyRotO, entity.yBodyRot);
        boolean rests = entity.resting();
        return new Picture(insect.path, insect.order == Insect.Order.MOTH, pen -> {
            pen.move(0.0, 0.08, 0.0).turn('y', -yaw);
            if (insect.order == Insect.Order.FLY) {
                fly(pen, age, rests);
            } else {
                wings(pen, age, rests, insect.order == Insect.Order.MOTH);
            }
        });
    }

    private static void fly(Pen pen, float age, boolean rests) {
        pen.scale(0.42).box(-1.5, 0, -3, 1.5, 3, 2, 8, 0).box(-1.7, 0.3, 2, 1.7, 2.9, 4, 8, 8);
        double beat = rests ? 8.0 : 25.0 + Math.sin(age * 2.6) * 40.0;
        for (int side = -1; side <= 1; side += 2) {
            pen.keep().move(side * 0.05, 0.19, 0.03).turn('y', side * (rests ? 14 : 40)).turn('z', side * beat);
            pen.sheet(0, 0, side * 4, -8, 0, 7, 0, 3, 8).back();
        }
        // Six legs in one sheet
        pen.sheet(-3, -2.5, 3, 2.5, -0.2, 0, 10, 6, 15);
    }

    private static void wings(Pen pen, float age, boolean rests, boolean moth) {
        double lean = rests ? 0 : 18;
        pen.scale(moth ? 0.58 : 0.5).turn('x', -lean);
        pen.box(-0.6, -0.6, -4, 0.6, 0.6, 4, 8, 6);
        pen.sheet(-2.5, 8, 2.5, 4, 0.3, 11, 0, 16, 4);
        // A resting butterfly holds its wings up and opens them now and then, a moth lays them flat
        double beat = rests ? moth ? 6 : 62 + Math.sin(age * 0.09) * 22 : 18 + Math.sin(age * (moth ? 1.1 : 0.85)) * 52;
        for (int side = -1; side <= 1; side += 2) {
            pen.keep().move(side * 0.03, 0.02, 0.0).turn('z', side * beat);
            pen.sheet(side * 8, 6, 0, -6, 0, 0, 0, 8, 12).back();
        }
    }
}
