/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * A crop in a field or a bush with fruit.
 * In: a line of core/Crop. Out: a block that grows in four steps and is picked with a click.
 * INVARIANT: a click on a ripe plant never destroys it, bushes keep their branches and field crops start again.
 * INVARIANT: grows on every soil of its kind, wet farmland is only faster.
 */
package woldan.chloris.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import woldan.chloris.core.Crop;
import woldan.chloris.platform.ChlorisVersionBridge;
import woldan.chloris.platform.CropBase;
import woldan.chloris.registry.ChlorisCrops;
import woldan.chloris.world.WormSoil;

public class CropPlant extends CropBase {
    private static final VoxelShape[] FIELD = {box(2, 0, 2, 14, 4, 14), box(1, 0, 1, 15, 7, 15), box(1, 0, 1, 15, 11, 15), box(1, 0, 1, 15, 13, 15)};
    private static final VoxelShape[] BUSH = {box(4, 0, 4, 12, 8, 12), box(2, 0, 2, 14, 14, 14), box(1, 0, 1, 15, 15, 15), box(1, 0, 1, 15, 16, 15)};

    protected final Crop crop;
    private final TagKey<Block> soil;

    public CropPlant(Crop crop, Properties properties) {
        super(properties);
        this.crop = crop;
        this.soil = ChlorisVersionBridge.tag(Registries.BLOCK, "grows_on/" + switch (crop.kind) {
            case DESERT -> "arid";
            case WATER -> "paddy";
            default -> "ground";
        });
    }

    public Crop crop() {
        return crop;
    }

    @Override
    protected ItemLike getBaseSeedId() {
        return ChlorisCrops.seed(crop);
    }

    @Override
    protected boolean mayPlaceOn(BlockState ground, BlockGetter level, BlockPos pos) {
        return ground.is(soil);
    }

    @Override
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        BlockPos below = pos.below();
        return mayPlaceOn(level.getBlockState(below), level, below);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return (crop.kind == Crop.Kind.FIELD || crop.kind == Crop.Kind.WATER ? FIELD : BUSH)[getAge(state)];
    }

    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (isMaxAge(state) || level.getRawBrightness(pos, 0) < 9) {
            return;
        }
        BlockState ground = level.getBlockState(pos.below());
        boolean wet = ground.hasProperty(FarmBlock.MOISTURE) && ground.getValue(FarmBlock.MOISTURE) > 0;
        if (random.nextInt(crop.patience(wet)) == 0) {
            level.setBlock(pos, state.setValue(STEP, getAge(state) + 1), 2);
        }
    }

    // Keeps the water of the lotus, the one of the game starts from the plain state
    @Override
    public void growCrops(Level level, BlockPos pos, BlockState state) {
        level.setBlock(pos, state.setValue(STEP, Math.min(Crop.OLDEST, getAge(state) + 1)), 2);
    }

    @Override
    protected boolean touched(BlockState state, Level level, BlockPos pos, Player player) {
        if (!isMaxAge(state)) {
            return false;
        }
        if (level instanceof ServerLevel server) {
            Block.popResource(level, pos, new ItemStack(ChlorisCrops.fruit(crop), 2 + server.getRandom().nextInt(2)));
            WormSoil.harvested(server, player, pos, state, null, player.getMainHandItem());
            PlantEffects.play(level, pos, SoundEvents.SWEET_BERRY_BUSH_PICK_BERRIES, 0.8F, 0.9F + server.getRandom().nextFloat() * 0.2F);
            level.setBlock(pos, state.setValue(STEP, crop.picked()), 2);
        }
        return true;
    }

    @Override
    protected void brushed(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (crop.kind == Crop.Kind.THORNY && getAge(state) > 0 && level instanceof ServerLevel && entity instanceof LivingEntity
                && !entity.isSteppingCarefully() && !PlantEffects.insect(entity) && entity.tickCount % 20 == 0) {
            entity.hurt(level.damageSources().sweetBerryBush(), 1.0F);
        }
    }
}
