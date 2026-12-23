/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * The net: catches the insect one looks at, also without hitting its tiny body exactly.
 * In: a click into the air or at an insect. Out: the insect as an item, one use less.
 * INVARIANT: the server picks the insect, so a client cannot reach further than REACH.
 */
package woldan.chloris.item;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import woldan.chloris.block.PlantEffects;
import woldan.chloris.entity.InsectEntity;
import woldan.chloris.platform.HandItem;
import woldan.chloris.platform.WorldRules;
import woldan.chloris.registry.ChlorisItems;
import woldan.chloris.registry.ChlorisSounds;

public final class BugNetItem extends HandItem {
    private static final double REACH = 4.5;
    /** How far beside the middle of the view it still catches. */
    private static final double WIDE = 1.0;

    public BugNetItem(Properties properties) {
        super(properties);
    }

    @Override
    protected boolean used(Level level, Player player, InteractionHand hand, ItemStack stack) {
        if (level instanceof ServerLevel server) {
            InsectEntity insect = aim(server, player);
            level.playSound((Entity) null, player.blockPosition(), ChlorisSounds.NET_SWING.get(), SoundSource.PLAYERS, 0.6F,
                    0.9F + level.getRandom().nextFloat() * 0.3F);
            if (insect != null) {
                ItemStack caught = new ItemStack(ChlorisItems.insect(insect.insect()));
                server.sendParticles(ParticleTypes.POOF, insect.getX(), insect.getY() + 0.1, insect.getZ(), 3, 0.05, 0.05, 0.05, 0.01);
                insect.discard();
                PlantEffects.give(player, caught);
                level.playSound((Entity) null, player.blockPosition(), ChlorisSounds.NET_CATCH.get(), SoundSource.PLAYERS, 0.7F, 1.2F);
                WorldRules.wear(stack, player, hand == InteractionHand.MAIN_HAND);
            }
        }
        return true;
    }

    private static InsectEntity aim(ServerLevel level, Player player) {
        Vec3 eye = player.getEyePosition();
        Vec3 view = player.getViewVector(1.0F);
        InsectEntity best = null;
        double least = WIDE;
        for (InsectEntity insect : level.getEntitiesOfClass(InsectEntity.class, player.getBoundingBox().inflate(REACH + 1.0))) {
            Vec3 way = insect.getBoundingBox().getCenter().subtract(eye);
            double ahead = way.dot(view);
            double beside = way.subtract(view.scale(ahead)).length();
            if (insect.isAlive() && ahead > 0.0 && ahead <= REACH && beside < least && player.hasLineOfSight(insect)) {
                best = insect;
                least = beside;
            }
        }
        return best;
    }
}
