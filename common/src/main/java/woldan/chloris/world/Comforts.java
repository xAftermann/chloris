/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * What the five effects of the kitchen do.
 * In: a comfort that is due. Out: small changes to whoever drank the tea.
 * INVARIANT: a call looks at a dozen blocks at most and only at loaded ones.
 */
package woldan.chloris.world;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import woldan.chloris.block.PlantEffects;
import woldan.chloris.core.Comfort;
import woldan.chloris.platform.ChlorisVersionBridge;

public final class Comforts {
    private Comforts() {
    }

    public static void feel(Comfort comfort, ServerLevel level, LivingEntity entity) {
        switch (comfort) {
            case BOTANICAL_VITALITY -> {
                if (entity.getHealth() < entity.getMaxHealth()) {
                    entity.heal(1.0F);
                }
            }
            case SOOTHING_CALM -> {
                ChlorisVersionBridge.clearHead(entity);
                if (entity instanceof ServerPlayer player) {
                    player.resetStat(Stats.CUSTOM.get(Stats.TIME_SINCE_REST));
                }
            }
            case GREEN_THUMB -> tend(level, entity.blockPosition());
            case WARMING_COMFORT -> entity.setTicksFrozen(0);
            case SHARED_TABLE -> {
                if (entity instanceof Player player) {
                    // Takes back a part of what running and digging cost
                    player.getFoodData().addExhaustion(-0.25F);
                }
            }
            case COOLING_COMFORT -> {
                if (entity.isOnFire() && !entity.isInLava()) {
                    entity.setRemainingFireTicks(Math.max(0, entity.getRemainingFireTicks() - 20));
                }
            }
        }
    }

    /** Helps one plant close by. */
    private static void tend(ServerLevel level, BlockPos middle) {
        RandomSource random = level.getRandom();
        for (int i = 0; i < 12; i++) {
            BlockPos pos = middle.offset(random.nextInt(7) - 3, random.nextInt(3) - 1, random.nextInt(7) - 3);
            if (level.isLoaded(pos)) {
                BlockState state = level.getBlockState(pos);
                if (state.isRandomlyTicking() && PlantEffects.tended(state)) {
                    PlantEffects.nudge(level, pos, random);
                    return;
                }
            }
        }
    }
}
