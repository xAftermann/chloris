/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * An earthworm in the hand, thrown with a click.
 * In: a click. Out: a ThrownEarthworm that flies in an arc.
 * INVARIANT: a worm thrown at the ground in reach takes the same way, there is no second path that places it.
 */
package woldan.chloris.item;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import woldan.chloris.block.PlantEffects;
import woldan.chloris.entity.ThrownEarthworm;
import woldan.chloris.platform.HandItem;
import woldan.chloris.registry.ChlorisSounds;

public final class EarthwormItem extends HandItem {
    public EarthwormItem(Properties properties) {
        super(properties);
    }

    @Override
    protected boolean used(Level level, Player player, InteractionHand hand, ItemStack stack) {
        if (level instanceof ServerLevel server) {
            ThrownEarthworm worm = new ThrownEarthworm(player, server, stack.copyWithCount(1));
            worm.shootFromRotation(player, player.getXRot(), player.getYRot(), -10.0F, 0.6F, 1.0F);
            server.addFreshEntity(worm);
            level.playSound((Entity) null, player.blockPosition(), ChlorisSounds.WORM_THROW.get(), SoundSource.PLAYERS, 0.5F,
                    0.8F + level.getRandom().nextFloat() * 0.3F);
            PlantEffects.take(player, stack);
        }
        return true;
    }
}
