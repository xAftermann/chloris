/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * An earthworm in the air.
 * In: the throw of a player. Out: a worm that digs itself in where it lands, or an item where it cannot.
 * INVARIANT: only the top of a soil takes a worm, the side of a block does not.
 */
package woldan.chloris.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import woldan.chloris.platform.ThrownItem;
import woldan.chloris.registry.ChlorisEntities;
import woldan.chloris.registry.ChlorisItems;
import woldan.chloris.world.WormSoil;

public final class ThrownEarthworm extends ThrownItem {
    public ThrownEarthworm(EntityType<? extends ThrownEarthworm> type, Level level) {
        super(type, level);
    }

    public ThrownEarthworm(LivingEntity thrower, Level level, ItemStack stack) {
        super(ChlorisEntities.THROWN_EARTHWORM.get(), thrower, level, stack);
    }

    @Override
    protected Item getDefaultItem() {
        return ChlorisItems.EARTHWORM.get();
    }

    @Override
    protected void landed(ServerLevel level, HitResult hit) {
        Vec3 at = hit.getLocation();
        if (hit instanceof BlockHitResult block) {
            // A crop stands on its soil, a worm that hits it slips down
            for (BlockPos soil : new BlockPos[] {block.getBlockPos(), block.getBlockPos().below()}) {
                if (block.getDirection() == Direction.UP && WormSoil.accepts(level, soil)
                        || soil != block.getBlockPos() && level.getBlockState(block.getBlockPos()).getCollisionShape(level, block.getBlockPos()).isEmpty()
                        && WormSoil.accepts(level, soil)) {
                    EarthwormEntity.place(level, soil, Mth.clamp(at.x, soil.getX() + 0.15, soil.getX() + 0.85),
                            Mth.clamp(at.z, soil.getZ() + 0.15, soil.getZ() + 0.85), true).from(getOwner());
                    return;
                }
            }
        }
        level.addFreshEntity(new ItemEntity(level, at.x, at.y + 0.1, at.z, getItem().copyWithCount(1)));
    }
}
