/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * Carries the worm soils of one chunk to the screens, one entity for all of them.
 * In: the text of core/SoilCode from world/WormSoil. Out: patches, where to draw the dark earth and how bright.
 * INVARIANT: only a picture. The truth is in WormStore, a lost mark comes back within a second.
 * INVARIANT: sends nothing by itself, the game does that when the text changes.
 */
package woldan.chloris.entity;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import woldan.chloris.core.SoilCode;
import woldan.chloris.platform.ChlorisVersionBridge;
import woldan.chloris.platform.QuietEntity;
import woldan.chloris.registry.ChlorisTags;

public final class SoilMark extends QuietEntity {
    private static final EntityDataAccessor<String> SOILS = SynchedEntityData.defineId(SoilMark.class, EntityDataSerializers.STRING);
    private static final int REFRESH = 10;
    /** The version of the ledger that was sent, server only. */
    public int version = -1;
    /** Brightness of every patch, filled by the renderer. */
    public int[] lights;
    private List<Mark> patches = List.of();

    /** The top of one soil in the world. */
    public record Mark(double x, double y, double z, int turn, BlockPos above) {
    }

    public SoilMark(EntityType<? extends SoilMark> type, Level level) {
        super(type, level);
        noPhysics = true;
        setNoGravity(true);
    }

    @Override
    protected void defaults(Defaults defaults) {
        defaults.set(SOILS, "");
    }

    public void soils(String text) {
        entityData.set(SOILS, text);
    }

    public String soils() {
        return entityData.get(SOILS);
    }

    /** What to draw, client only. */
    public List<Mark> patches() {
        return patches;
    }

    @Override
    public void tick() {
        if (level().isClientSide()) {
            if ((tickCount + getId()) % REFRESH == 0 || tickCount <= 1) {
                refresh();
            }
            if (!patches.isEmpty() && random.nextInt(60) == 0) {
                Mark mark = patches.get(random.nextInt(patches.size()));
                BlockState soil = level().getBlockState(mark.above().below());
                for (int i = 0; i < 3; i++) {
                    level().addParticle(new BlockParticleOption(ParticleTypes.BLOCK, soil), mark.x() + 0.3 + random.nextDouble() * 0.4,
                            mark.y() + 0.03, mark.z() + 0.3 + random.nextDouble() * 0.4, 0.0, 0.04, 0.0);
                }
            }
        }
    }

    private void refresh() {
        String text = soils();
        List<Mark> found = new ArrayList<>();
        int left = blockPosition().getX() & ~15;
        int front = blockPosition().getZ() & ~15;
        for (int i = 0; i < SoilCode.count(text); i++) {
            BlockPos pos = new BlockPos(left + SoilCode.x(text, i), SoilCode.y(text, i), front + SoilCode.z(text, i));
            BlockState state = level().getBlockState(pos);
            BlockPos above = pos.above();
            if (state.is(ChlorisTags.WORM_SOIL) && !ChlorisVersionBridge.covers(level(), above)) {
                found.add(new Mark(pos.getX(), pos.getY() + state.getShape(level(), pos).max(Direction.Axis.Y), pos.getZ(),
                        (pos.getX() * 31 + pos.getZ() * 17 ^ pos.getY()) & 3, above));
            }
        }
        patches = found;
        lights = null;
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return distance < 80.0 * 80.0;
    }
}
