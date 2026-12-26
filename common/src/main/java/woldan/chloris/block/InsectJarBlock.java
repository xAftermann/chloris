/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * A glass jar with a bit of earth, a home for one insect that glows softly.
 * In: a caught insect in the hand, or an empty hand. Out: the insect on show, or back.
 * INVARIANT: the insect is the block state (0 empty, otherwise the place in core/Insect plus one), there is no block entity.
 */
package woldan.chloris.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import woldan.chloris.core.Insect;
import woldan.chloris.item.InsectItem;
import woldan.chloris.platform.GardenTab;
import woldan.chloris.platform.HandBlock;
import woldan.chloris.registry.ChlorisItems;
import woldan.chloris.registry.ChlorisSounds;

public final class InsectJarBlock extends HandBlock {
    public static final IntegerProperty INSECT = IntegerProperty.create("insect", 0, Insect.values().length);
    private static final VoxelShape SHAPE = Shapes.or(box(3, 0, 3, 13, 12, 13), box(5, 12, 5, 11, 15, 11));

    public InsectJarBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(INSECT, 0));
    }

    public static int light(BlockState state) {
        int insect = state.getValue(INSECT);
        return insect == 0 ? 0 : switch (Insect.values()[insect - 1].order) {
            case FLY -> 4;
            case BUTTERFLY -> 9;
            case MOTH -> 13;
        };
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(INSECT);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected boolean touched(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, ItemStack stack) {
        int insect = state.getValue(INSECT);
        if (insect == 0 && stack.getItem() instanceof InsectItem item) {
            if (!level.isClientSide()) {
                level.setBlock(pos, state.setValue(INSECT, item.insect.ordinal() + 1), 3);
                PlantEffects.take(player, stack);
                PlantEffects.play(level, pos, ChlorisSounds.JAR_CLOSE.get(), 0.8F, 1.0F);
                GardenTab.done(player, "jar");
            }
            return true;
        } else if (insect > 0 && stack.isEmpty() && hand == InteractionHand.MAIN_HAND) {
            if (!level.isClientSide()) {
                level.setBlock(pos, state.setValue(INSECT, 0), 3);
                PlantEffects.give(player, new ItemStack(ChlorisItems.insect(Insect.values()[insect - 1])));
                PlantEffects.play(level, pos, ChlorisSounds.JAR_OPEN.get(), 0.8F, 1.0F);
            }
            return true;
        }
        return false;
    }
}
