/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * A caught insect. Let go anywhere, put into a jar or fed to a plant.
 * In: a click on a block. Out: the same insect, which now stays for good.
 * INVARIANT: the variant is the item, so no version of the game needs extra data on the stack.
 */
package woldan.chloris.item;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import woldan.chloris.block.PlantEffects;
import woldan.chloris.core.Insect;
import woldan.chloris.entity.InsectEntity;
import woldan.chloris.platform.HandItem;
import woldan.chloris.registry.ChlorisEntities;
import woldan.chloris.registry.ChlorisSounds;

public final class InsectItem extends HandItem {
    public final Insect insect;

    public InsectItem(Insect insect, Properties properties) {
        super(properties);
        this.insect = insect;
    }

    @Override
    protected boolean placed(UseOnContext context) {
        BlockPos pos = context.getClickedPos().relative(context.getClickedFace());
        Level level = context.getLevel();
        if (!level.getBlockState(pos).getCollisionShape(level, pos).isEmpty()) {
            return false;
        }
        if (level instanceof ServerLevel server) {
            InsectEntity free = ChlorisEntities.make(ChlorisEntities.of(insect.order), server);
            free.variant(insect.variant());
            free.setPersistenceRequired();
            free.setPos(pos.getX() + 0.5, pos.getY() + 0.4, pos.getZ() + 0.5);
            server.addFreshEntity(free);
            level.playSound((Entity) null, pos, ChlorisSounds.NET_CATCH.get(), SoundSource.NEUTRAL, 0.5F, 1.5F);
            if (context.getPlayer() == null) {
                context.getItemInHand().shrink(1);
            } else {
                PlantEffects.take(context.getPlayer(), context.getItemInHand());
            }
        }
        return true;
    }
}
