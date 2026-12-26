/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * Particles, sounds and small gifts that several plants share.
 * In: a place and what happens there. Out: particles for everybody near, sounds, items in the inventory.
 * INVARIANT: burst, play and give run on the server, drift runs in the client.
 */
package woldan.chloris.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import woldan.chloris.core.ChlorisConfig;
import woldan.chloris.platform.ChlorisVersionBridge;
import woldan.chloris.registry.ChlorisTags;

public final class PlantEffects {
    private PlantEffects() {
    }

    /** One grain of pollen above the plant, called from animateTick. */
    static void drift(Level level, BlockPos pos, RandomSource random, int color, double height) {
        for (int i = ChlorisConfig.Ambience.grains(random.nextDouble()); i > 0; i--) {
            level.addParticle(ChlorisVersionBridge.dust(color, 0.45F + random.nextFloat() * 0.3F),
                    pos.getX() + 0.2 + random.nextDouble() * 0.6, pos.getY() + height + random.nextDouble() * 0.3,
                    pos.getZ() + 0.2 + random.nextDouble() * 0.6, 0.0, 0.015, 0.0);
        }
    }

    static void burst(ServerLevel level, BlockPos pos, ParticleOptions kind, int count, double height, double spread) {
        level.sendParticles(kind, pos.getX() + 0.5, pos.getY() + height, pos.getZ() + 0.5, count, spread, spread * 0.6, spread, 0.02);
    }

    public static void play(Level level, BlockPos pos, SoundEvent sound, float volume, float pitch) {
        level.playSound((Entity) null, pos, sound, SoundSource.BLOCKS, volume, pitch);
    }

    /** Takes one item from the hand, not in creative mode. */
    public static void take(Player player, ItemStack stack) {
        if (!player.getAbilities().instabuild) {
            stack.shrink(1);
        }
    }

    public static void give(Player player, ItemStack gift) {
        player.getInventory().placeItemBackInInventory(gift);
    }

    /** One extra random tick for a plant, the same as a moment of luck in the usual growth. */
    public static void nudge(ServerLevel level, BlockPos pos, RandomSource random) {
        BlockState state = level.getBlockState(pos);
        if (state.isRandomlyTicking() && tended(state)) {
            state.randomTick(level, pos, random);
            burst(level, pos, ParticleTypes.HAPPY_VILLAGER, 3, 0.4, 0.25);
        }
    }

    /** Plants that pollen, dew and a green thumb help along. */
    public static boolean tended(BlockState state) {
        return state.is(BlockTags.CROPS) || state.is(ChlorisTags.POLLINATED);
    }

    static boolean insect(Entity entity) {
        return entity.isAlive() && entity.getType().is(ChlorisTags.INSECTS);
    }
}
