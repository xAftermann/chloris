/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * Small particles of the kitchen: a white wisp of steam and a crumb.
 * In: a place and a speed. Out: one particle, smaller than the one of the game it is made from.
 * INVARIANT: the class of the setting moved between versions, so it is compared by name.
 * INVARIANT: follows the particle setting of the game, with minimal particles there is nothing.
 */
package woldan.chloris.platform.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.Particle;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

public final class Wisp {
    private Wisp() {
    }

    public static boolean wanted(Minecraft game) {
        return !game.options.particles().get().name().equals("MINIMAL");
    }

    public static void crumb(Minecraft game, ItemStack food, Vec3 place, double x, double y, double z) {
        Particle crumb = game.particleEngine.createParticle(new ItemParticleOption(ParticleTypes.ITEM, food), place.x, place.y, place.z, x, y, z);
        if (crumb != null) {
            crumb.scale(0.55F);
        }
    }

    public static void rise(Minecraft game, double x, double y, double z, RandomSource random) {
        Particle smoke = game.particleEngine.createParticle(ParticleTypes.POOF, x, y, z, 0.0, 0.0, 0.0);
        if (smoke != null) {
            // The cloud of the game flies apart, steam goes straight up
            smoke.setParticleSpeed((random.nextDouble() - 0.5) * 0.006, 0.010 + random.nextDouble() * 0.008, (random.nextDouble() - 0.5) * 0.006);
            smoke.scale(0.16F + random.nextFloat() * 0.10F);
            smoke.setLifetime(14 + random.nextInt(12));
        }
    }
}
