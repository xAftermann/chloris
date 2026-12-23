/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * Brings insects and rain worms into the world, a few around every player.
 * In: the players of a world, now and then. Out: new entities where they fit.
 * INVARIANT: never more than insects.maxPerPlayer within sight of a player, so a server pays the same small price per player.
 * INVARIANT: looks at a handful of blocks per try, no chunk is loaded.
 */
package woldan.chloris.world;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import woldan.chloris.core.ChlorisConfig;
import woldan.chloris.core.Insect;
import woldan.chloris.core.PlantRules;
import woldan.chloris.entity.EarthwormEntity;
import woldan.chloris.entity.InsectEntity;
import woldan.chloris.platform.ChlorisVersionBridge;
import woldan.chloris.platform.WorldRules;
import woldan.chloris.registry.ChlorisEntities;
import woldan.chloris.registry.ChlorisSounds;
import woldan.chloris.registry.ChlorisTags;

public final class InsectLife {
    private static final int SIGHT = 32;
    private static final int WORMS = 4;

    private InsectLife() {
    }

    static void step(ServerLevel level) {
        if (!WorldRules.spawns(level) || !ChlorisVersionBridge.hasDays(level)) {
            return;
        }
        RandomSource random = level.getRandom();
        for (Player player : level.players()) {
            if (player.isSpectator()) {
                continue;
            }
            if (ChlorisConfig.Insects.ENABLED.get()) {
                insects(level, player, random);
            }
            if (ChlorisConfig.Worms.ENABLED.get() && ChlorisConfig.Worms.RAIN.get() && level.isRaining()) {
                worms(level, player, random);
            }
        }
    }

    /** The first free block above the ground, null outside of loaded chunks. */
    private static BlockPos spot(ServerLevel level, Player player, RandomSource random, int from, int to) {
        double angle = random.nextDouble() * Math.PI * 2.0;
        double far = from + random.nextDouble() * (to - from);
        BlockPos pos = BlockPos.containing(player.getX() + Math.cos(angle) * far, player.getY(), player.getZ() + Math.sin(angle) * far);
        if (!level.isLoaded(pos)) {
            return null;
        }
        BlockPos top = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, pos);
        return Math.abs(top.getY() - player.getY()) <= SIGHT ? top : null;
    }

    private static void insects(ServerLevel level, Player player, RandomSource random) {
        int there = level.getEntitiesOfClass(InsectEntity.class, player.getBoundingBox().inflate(SIGHT)).size();
        if (there >= ChlorisConfig.Insects.PER_PLAYER.asInt()) {
            return;
        }
        BlockPos pos = spot(level, player, random, 8, 28);
        if (pos == null || !level.getBlockState(pos.above()).isAir()) {
            return;
        }
        Insect.Order order = wanted(level, pos, random);
        if (order != null && Insect.active(order, level.getDayTime(), level.isRainingAt(pos))) {
            spawn(level, ChlorisEntities.of(order), Vec3.atCenterOf(pos.above()));
        }
    }

    /** Who feels at home here. Every block around that somebody likes raises the chance. */
    private static Insect.Order wanted(ServerLevel level, BlockPos pos, RandomSource random) {
        if (level.getBiome(pos).is(ChlorisTags.FLY_BIOMES) && random.nextInt(4) == 0) {
            return Insect.Order.FLY;
        }
        boolean night = PlantRules.night(level.getDayTime());
        for (int i = 0; i < 48; i++) {
            BlockPos near = pos.offset(random.nextInt(11) - 5, random.nextInt(4) - 1, random.nextInt(11) - 5);
            if (!level.isLoaded(near)) {
                continue;
            }
            BlockState state = level.getBlockState(near);
            if (state.is(BlockTags.FLOWERS) || night && state.is(ChlorisTags.MOTH_LIGHTS)) {
                return night ? Insect.Order.MOTH : Insect.Order.BUTTERFLY;
            } else if (state.is(ChlorisTags.LURES) || state.is(ChlorisTags.FLY_BAIT)
                    || state.is(ChlorisTags.WORM_SOIL) && WormSoil.fertile(level, near)) {
                return Insect.Order.FLY;
            }
        }
        return null;
    }

    private static void spawn(ServerLevel level, EntityType<? extends InsectEntity> type, Vec3 at) {
        InsectEntity insect = ChlorisEntities.make(type, level);
        insect.setPos(at.x, at.y, at.z);
        insect.setYRot(level.getRandom().nextFloat() * 360.0F);
        level.addFreshEntity(insect);
    }

    private static void worms(ServerLevel level, Player player, RandomSource random) {
        if (random.nextInt(4) != 0
                || level.getEntitiesOfClass(EarthwormEntity.class, player.getBoundingBox().inflate(16.0)).size() >= WORMS) {
            return;
        }
        BlockPos pos = spot(level, player, random, 3, 14);
        if (pos != null && level.isRainingAt(pos) && level.getBlockState(pos).getCollisionShape(level, pos).isEmpty()
                && level.getBlockState(pos.below()).is(ChlorisTags.WORM_SOIL)) {
            EarthwormEntity.place(level, pos.below(), pos.getX() + 0.2 + random.nextDouble() * 0.6,
                    pos.getZ() + 0.2 + random.nextDouble() * 0.6, false);
            level.playSound((Entity) null, pos, ChlorisSounds.WORM_BURROW.get(), SoundSource.NEUTRAL, 0.4F, 1.3F);
        }
    }
}
