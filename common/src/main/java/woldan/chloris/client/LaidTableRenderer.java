/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * Plates, bowls and glasses on a table, and what lies in a stone oven.
 * In: a LaidTable. Out: the same shapes as in front of the own player, smaller.
 * INVARIANT: far tables get plain shapes, a laid table has some thousand faces.
 */
package woldan.chloris.client;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.item.ItemStack;
import woldan.chloris.block.StoneOvenBlock;
import woldan.chloris.core.KitchenRules;
import woldan.chloris.entity.LaidTable;
import woldan.chloris.platform.client.SmallRenderer;

public final class LaidTableRenderer extends SmallRenderer<LaidTable> {
    private static final double NEAR = 14.0;

    public LaidTableRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected Picture picture(LaidTable table, float partial) {
        boolean oven = table.level().getBlockState(table.blockPosition()).getBlock() instanceof StoneOvenBlock;
        Minecraft game = Minecraft.getInstance();
        boolean fine = game.player != null && game.player.distanceToSqr(table) < NEAR * NEAR;
        List<MealTable.Laid> plates = new ArrayList<>();
        for (int seat = 0; seat < KitchenRules.SEATS; seat++) {
            ItemStack stack = table.plate(seat);
            plates.add(stack.isEmpty() ? null : MealTable.laid(stack, (double) table.eaten(seat) / KitchenRules.BITES, oven, fine));
        }
        double out = (oven ? 2.5 : 3.45) / 16.0;
        return new Picture("table", false, pen -> {
            for (int seat = 0; seat < KitchenRules.SEATS; seat++) {
                MealTable.Laid plate = plates.get(seat);
                if (plate != null) {
                    pen.keep().move(KitchenRules.seatX(seat) * out, 0, KitchenRules.seatZ(seat) * out)
                            .turn('y', Math.toDegrees(Math.atan2(KitchenRules.seatX(seat), KitchenRules.seatZ(seat))));
                    MealTable.draw(pen, plate);
                    pen.back();
                }
            }
        });
    }
}
