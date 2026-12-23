/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * An effect whose work is a call on the server every few ticks.
 * In: a line of core/Comfort. Out: calls to world/Comforts.
 * INVARIANT: nothing happens on the client, the game itself shows the icon.
 */
package woldan.chloris.platform;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import woldan.chloris.core.Comfort;
import woldan.chloris.world.Comforts;

public final class EffectBase extends MobEffect {
    private final Comfort comfort;

    public EffectBase(Comfort comfort) {
        super(MobEffectCategory.BENEFICIAL, comfort.color);
        this.comfort = comfort;
    }

    //? if >=1.21.2
    @Override
    public boolean applyEffectTick(ServerLevel level, LivingEntity entity, int amplifier) {
        Comforts.feel(comfort, level, entity);
        return true;
    }
    //? elif >=1.20.5
    //~ @Override
    //~ public boolean applyEffectTick(LivingEntity entity, int amplifier) {
    //~     if (entity.level() instanceof ServerLevel level) {
    //~         Comforts.feel(comfort, level, entity);
    //~     }
    //~     return true;
    //~ }
    //? else
    //~ @Override
    //~ public void applyEffectTick(LivingEntity entity, int amplifier) {
    //~     if (entity.level() instanceof ServerLevel level) {
    //~         Comforts.feel(comfort, level, entity);
    //~     }
    //~ }
    //? end

    //? if >=1.20.2
    @Override
    public boolean shouldApplyEffectTickThisTick(int left, int amplifier) {
        return comfort.due(left);
    }
    //? else
    //~ @Override
    //~ public boolean isDurationEffectTick(int left, int amplifier) {
    //~     return comfort.due(left);
    //~ }
    //? end
}
