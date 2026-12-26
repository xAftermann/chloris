/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * An earthworm on the ground. Either the rain drove it out, or somebody gave it to the soil and it digs itself in.
 * In: the block below. Out: worm soil after the dive, or a worm in the hand of whoever picks it up.
 * INVARIANT: only a given worm makes soil fertile, one from the rain just leaves.
 * INVARIANT: a given worm is never lost. When the soil is gone or full, it lies there as an item.
 */
package woldan.chloris.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import woldan.chloris.core.WormRules;
import woldan.chloris.platform.GardenTab;
import woldan.chloris.platform.QuietEntity;
import woldan.chloris.registry.ChlorisEntities;
import woldan.chloris.registry.ChlorisItems;
import woldan.chloris.registry.ChlorisSounds;
import woldan.chloris.registry.ChlorisTags;
import woldan.chloris.world.WormSoil;

public final class EarthwormEntity extends QuietEntity {
    private static final EntityDataAccessor<Boolean> DIVING = SynchedEntityData.defineId(EarthwormEntity.class, EntityDataSerializers.BOOLEAN);
    /** Ticks since the dive began, client only. */
    public int dive;
    private boolean given;
    /** Who gave it, null for nobody. Known for the second and a half the dive takes. */
    private Player giver;
    private int life;

    public EarthwormEntity(EntityType<? extends EarthwormEntity> type, Level level) {
        super(type, level);
        life = 600 + random.nextInt(600);
    }

    /** Puts a worm onto the soil below pos. */
    public static EarthwormEntity place(ServerLevel level, BlockPos soil, double x, double z, boolean given) {
        EarthwormEntity worm = new EarthwormEntity(ChlorisEntities.EARTHWORM.get(), level);
        double top = level.getBlockState(soil).getCollisionShape(level, soil).max(Direction.Axis.Y);
        worm.setPos(x, soil.getY() + (Double.isFinite(top) ? top : 1.0), z);
        worm.setYRot(level.getRandom().nextFloat() * 360.0F);
        worm.given = given;
        if (given) {
            worm.dive();
        }
        level.addFreshEntity(worm);
        return worm;
    }

    public void from(Entity somebody) {
        giver = somebody instanceof Player player ? player : null;
    }

    @Override
    protected void defaults(Defaults defaults) {
        defaults.set(DIVING, false);
    }

    public boolean diving() {
        return entityData.get(DIVING);
    }

    private void dive() {
        entityData.set(DIVING, true);
        life = WormRules.DIVE_TICKS;
    }

    private BlockPos soil() {
        return BlockPos.containing(getX(), getY() - 0.1, getZ());
    }

    @Override
    public void tick() {
        super.tick();
        if (!(level() instanceof ServerLevel level)) {
            dive += diving() ? 1 : 0;
            return;
        }
        BlockPos soil = soil();
        BlockState state = level.getBlockState(soil);
        if (!state.is(ChlorisTags.WORM_SOIL)) {
            leave(level);
            return;
        }
        if (diving() && life % 6 == 0) {
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, state), getX(), getY() + 0.05, getZ(), 5, 0.12, 0.03, 0.12, 0.02);
        }
        if (--life > 0) {
            return;
        }
        if (!diving()) {
            dive();
        } else if (given && !WormSoil.feed(level, soil)) {
            leave(level);
        } else {
            level.playSound((Entity) null, soil, ChlorisSounds.WORM_BURROW.get(), SoundSource.BLOCKS, 0.7F, 0.9F + random.nextFloat() * 0.2F);
            discard();
            if (giver != null) {
                GardenTab.done(giver, "wormsoil");
            }
        }
    }

    private void leave(ServerLevel level) {
        discard();
        if (given) {
            level.addFreshEntity(new ItemEntity(level, getX(), getY() + 0.1, getZ(), new ItemStack(ChlorisItems.EARTHWORM.get())));
        }
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        if (!level().isClientSide() && isAlive()) {
            discard();
            player.getInventory().placeItemBackInInventory(new ItemStack(ChlorisItems.EARTHWORM.get()));
            level().playSound((Entity) null, blockPosition(), ChlorisSounds.WORM_PICK.get(), SoundSource.NEUTRAL, 0.6F, 1.2F);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public boolean isPickable() {
        return !isRemoved();
    }
}
