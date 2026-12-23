/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * The butterfly: from flower to flower by day, with pollen on its legs.
 * In: every block in minecraft:flowers. Out: a visit for world/PollinationWork after each rest.
 * INVARIANT: decides nothing about hybrids itself, core/Pollination does.
 */
package woldan.chloris.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import woldan.chloris.core.Insect;
import woldan.chloris.world.PollinationWork;

public final class ButterflyEntity extends InsectEntity {
    public ButterflyEntity(EntityType<? extends ButterflyEntity> type, Level level) {
        super(type, level, Insect.Order.BUTTERFLY);
    }

    @Override
    protected int likes(ServerLevel level, BlockState state, BlockPos pos) {
        return state.is(BlockTags.FLOWERS) ? 1 : 0;
    }

    @Override
    protected Vec3 seat(ServerLevel level, BlockPos pos) {
        return PollinationWork.petals(level, pos);
    }

    @Override
    protected int arrived(ServerLevel level, BlockPos pos) {
        return 60 + random.nextInt(100);
    }

    @Override
    protected void rested(ServerLevel level, BlockPos pos) {
        PollinationWork.visit(level, pos, random);
    }

    @Override
    protected double speed() {
        return 0.16;
    }

    @Override
    protected double flutter() {
        return 0.26;
    }
}
