/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * Carries out what core/Pollination decides: looks at the flowers around and plants the child.
 * In: a visit of a butterfly, moth or bee. Out: a new flower, a push for a crop, golden sparkles.
 * INVARIANT: a new plant only takes an empty place where it could stand anyway.
 */
package woldan.chloris.world;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.Vec3;
import woldan.chloris.block.PlantEffects;
import woldan.chloris.core.ChlorisConfig;
import woldan.chloris.core.Flora;
import woldan.chloris.core.Pollination;
import woldan.chloris.platform.ChlorisVersionBridge;
import woldan.chloris.platform.GardenTab;
import woldan.chloris.registry.ChlorisBlocks;
import woldan.chloris.registry.ChlorisSounds;

public final class PollinationWork {
    /** So near somebody notices a new flower. */
    private static final double WITNESS = 24.0;

    private PollinationWork() {
    }

    /** Where an insect sits on a flower. */
    public static Vec3 petals(ServerLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        double top = state.getShape(level, pos).max(Direction.Axis.Y);
        Vec3 middle = Vec3.atBottomCenterOf(pos).add(ChlorisVersionBridge.offset(state, level, pos));
        return middle.add(0.0, Double.isFinite(top) ? Math.max(0.15, top * 0.92) : 0.5, 0.0);
    }

    public static void visit(ServerLevel level, BlockPos pos, RandomSource random) {
        BlockState state = level.getBlockState(pos);
        if (!state.is(BlockTags.FLOWERS)) {
            return;
        }
        sparkle(level, petals(level, pos), 6);
        PlantEffects.nudge(level, pos.offset(random.nextInt(7) - 3, random.nextInt(3) - 1, random.nextInt(7) - 3), random);
        Flora visited = ChlorisBlocks.flora(state.getBlock());
        if (visited == null) {
            return;
        }
        List<Flora> near = new ArrayList<>();
        int crowd = 0;
        for (BlockPos other : BlockPos.betweenClosed(pos.offset(-Pollination.CROWD_REACH, -1, -Pollination.CROWD_REACH),
                pos.offset(Pollination.CROWD_REACH, 1, Pollination.CROWD_REACH))) {
            Flora flora = level.isLoaded(other) ? ChlorisBlocks.flora(level.getBlockState(other).getBlock()) : null;
            if (flora == visited && !upper(level.getBlockState(other))) {
                crowd++;
            } else if (flora != null && Math.abs(other.getX() - pos.getX()) <= Pollination.REACH
                    && Math.abs(other.getZ() - pos.getZ()) <= Pollination.REACH) {
                near.add(flora);
            }
        }
        Flora child = Pollination.visit(visited, near, crowd, random.nextDouble(), ChlorisConfig.Breeding.HYBRID.get(),
                random.nextDouble(), ChlorisConfig.Breeding.SPREAD.get());
        if (child != null) {
            plant(level, pos, child, random);
        }
    }

    private static boolean upper(BlockState state) {
        return state.hasProperty(DoublePlantBlock.HALF) && state.getValue(DoublePlantBlock.HALF) == DoubleBlockHalf.UPPER;
    }

    private static void plant(ServerLevel level, BlockPos parent, Flora child, RandomSource random) {
        BlockState state = ChlorisBlocks.of(child).defaultBlockState();
        for (int i = 0; i < 16; i++) {
            BlockPos pos = parent.offset(random.nextInt(5) - 2, random.nextInt(3) - 1, random.nextInt(5) - 2);
            if (!level.isLoaded(pos) || !level.getBlockState(pos).isAir() || !state.canSurvive(level, pos)) {
                continue;
            }
            if (state.getBlock() instanceof DoublePlantBlock) {
                if (!level.getBlockState(pos.above()).isAir()) {
                    continue;
                }
                DoublePlantBlock.placeAt(level, state, pos, 3);
            } else {
                level.setBlock(pos, state, 3);
            }
            sparkle(level, Vec3.atCenterOf(pos), child.hybrid() ? 30 : 10);
            if (child.hybrid()) {
                level.playSound((Entity) null, pos, ChlorisSounds.HYBRID_BLOOM.get(), SoundSource.BLOCKS, 0.8F, 1.0F);
                for (Player player : level.players()) {
                    if (player.distanceToSqr(Vec3.atCenterOf(pos)) < WITNESS * WITNESS) {
                        GardenTab.done(player, "hybrids");
                    }
                }
            }
            return;
        }
    }

    private static void sparkle(ServerLevel level, Vec3 at, int count) {
        level.sendParticles(ChlorisVersionBridge.dust(0xFFD65C, 0.7F), at.x, at.y + 0.1, at.z, count, 0.2, 0.12, 0.2, 0.01);
    }
}
