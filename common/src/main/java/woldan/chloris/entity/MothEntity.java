/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * The moth: circles lanterns and pollinates what blooms at night.
 * In: the blocks in chloris:moth_lights and glowing flowers. Out: rounds around the light, visits to flowers.
 * INVARIANT: the same visit as the butterfly, only the hour differs.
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
import woldan.chloris.registry.ChlorisTags;
import woldan.chloris.world.PollinationWork;

public final class MothEntity extends InsectEntity {
    public MothEntity(EntityType<? extends MothEntity> type, Level level) {
        super(type, level, Insect.Order.MOTH);
    }

    @Override
    protected int likes(ServerLevel level, BlockState state, BlockPos pos) {
        return state.is(ChlorisTags.MOTH_LIGHTS) ? 2 : state.is(BlockTags.FLOWERS) && random.nextInt(4) == 0 ? 2 : 0;
    }

    @Override
    protected Vec3 seat(ServerLevel level, BlockPos pos) {
        if (level.getBlockState(pos).is(BlockTags.FLOWERS)) {
            return PollinationWork.petals(level, pos);
        }
        double angle = random.nextDouble() * Math.PI * 2.0;
        return Vec3.atCenterOf(pos).add(Math.cos(angle) * 1.1, random.nextDouble() - 0.3, Math.sin(angle) * 1.1);
    }

    @Override
    protected int arrived(ServerLevel level, BlockPos pos) {
        return level.getBlockState(pos).is(BlockTags.FLOWERS) ? 60 + random.nextInt(80) : 0;
    }

    @Override
    protected void rested(ServerLevel level, BlockPos pos) {
        PollinationWork.visit(level, pos, random);
    }

    @Override
    protected double speed() {
        return 0.17;
    }

    @Override
    protected double flutter() {
        return 0.22;
    }
}
