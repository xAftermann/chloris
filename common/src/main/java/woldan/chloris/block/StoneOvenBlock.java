/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * The stone oven: a piece of wood keeps it hot for two minutes, up to four raw things lie on its floor and bake.
 * In: wood or coal, then what is raw. Out: what is baked, taken with an empty hand.
 * INVARIANT: what lies inside belongs to an entity/LaidTable, the block only knows whether it burns.
 */
package woldan.chloris.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import woldan.chloris.core.KitchenRules;
import woldan.chloris.entity.LaidTable;
import woldan.chloris.platform.GardenTab;
import woldan.chloris.registry.ChlorisSounds;
import woldan.chloris.registry.ChlorisTags;

public final class StoneOvenBlock extends KitchenBlock {
    /** The floor of the oven. */
    public static final double FLOOR = 4.1 / 16.0;

    public StoneOvenBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(BlockStateProperties.LIT, false));
    }

    public static int light(BlockState state) {
        return state.getValue(BlockStateProperties.LIT) ? 13 : 0;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(BlockStateProperties.LIT);
    }

    @Override
    protected boolean touched(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, ItemStack stack) {
        boolean lit = state.getValue(BlockStateProperties.LIT);
        if (stack.is(ChlorisTags.OVEN_FUEL)) {
            if (!lit && level instanceof ServerLevel server) {
                level.setBlock(pos, state.setValue(BlockStateProperties.LIT, true), 3);
                server.scheduleTick(pos, this, KitchenRules.FIRE);
                PlantEffects.take(player, stack);
                PlantEffects.play(level, pos, ChlorisSounds.KITCHEN_FIRE.get(), 1.0F, 0.9F);
                GardenTab.done(player, "oven");
            }
            // A second log must not be built against the hot oven by mistake
            return !player.isSecondaryUseActive();
        }
        LaidTable table = LaidTable.at(level, pos);
        if (!LaidTable.baked(stack).isEmpty()) {
            int free = table == null ? 0 : table.free(0, 1, 2, 3);
            if (free >= 0 && level instanceof ServerLevel server) {
                (table == null ? LaidTable.lay(server, pos, FLOOR) : table).serve(free, stack.copyWithCount(1));
                PlantEffects.take(player, stack);
            }
            return free >= 0;
        }
        if (!stack.isEmpty() || hand != InteractionHand.MAIN_HAND || table == null) {
            return false;
        }
        int ready = table.ready(!lit || player.isSecondaryUseActive());
        if (ready >= 0 && level instanceof ServerLevel) {
            boolean done = LaidTable.baked(table.plate(ready)).isEmpty();
            table.back(player, ready);
            if (done) {
                GardenTab.done(player, "baked");
            }
        }
        return ready >= 0;
    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (state.getValue(BlockStateProperties.LIT)) {
            level.setBlock(pos, state.setValue(BlockStateProperties.LIT, false), 3);
            PlantEffects.burst(level, pos, ParticleTypes.SMOKE, 8, 1.0, 0.2);
        }
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!state.getValue(BlockStateProperties.LIT)) {
            return;
        }
        Direction back = state.getValue(BlockStateProperties.HORIZONTAL_FACING).getOpposite();
        double side = (random.nextDouble() - 0.5) * 0.4;
        double x = pos.getX() + 0.5 + back.getStepX() * 0.28 + back.getStepZ() * side;
        double z = pos.getZ() + 0.5 + back.getStepZ() * 0.28 + back.getStepX() * side;
        level.addParticle(ParticleTypes.SMALL_FLAME, x, pos.getY() + 0.40, z, 0.0, 0.004, 0.0);
        if (random.nextInt(3) == 0) {
            level.addParticle(ParticleTypes.SMOKE, pos.getX() + 0.5, pos.getY() + 1.02, pos.getZ() + 0.5, 0.0, 0.03, 0.0);
        }
        if (random.nextInt(14) == 0) {
            level.playLocalSound(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, ChlorisSounds.KITCHEN_FIRE.get(), SoundSource.BLOCKS,
                    0.5F + random.nextFloat() * 0.3F, 0.7F + random.nextFloat() * 0.5F, false);
        }
    }
}
