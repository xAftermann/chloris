/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * A thrown item that does something where it lands.
 * In: the thrower and the stack. Out: landed on the server, at most once.
 * INVARIANT: gone after the first hit, whatever it was.
 */
package woldan.chloris.platform;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
//? if >=1.21.11
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
//? else
//~ import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
//? end

public abstract class ThrownItem extends ThrowableItemProjectile {
    protected ThrownItem(EntityType<? extends ThrownItem> type, Level level) {
        super(type, level);
    }

    protected ThrownItem(EntityType<? extends ThrownItem> type, LivingEntity thrower, Level level, ItemStack stack) {
        //? if >=1.21.2
        super(type, thrower, level, stack);
        //? else
        //~ super(type, thrower, level);
        //~ setItem(stack);
        //? end
    }

    protected abstract void landed(ServerLevel level, HitResult hit);

    @Override
    protected void onHit(HitResult hit) {
        super.onHit(hit);
        if (level() instanceof ServerLevel server && isAlive()) {
            landed(server, hit);
            discard();
        }
    }
}
