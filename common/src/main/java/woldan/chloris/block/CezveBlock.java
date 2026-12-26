/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * A small copper pot with a long handle for foamy coffee.
 * In: water, roasted coffee and something hot below, or hot sand as in the old coffee houses. Out: two cups.
 * INVARIANT: everything it holds is the state, see core/KitchenRules. There is no block entity.
 * INVARIANT: a block with a lit state only counts as hot while it burns.
 */
package woldan.chloris.block;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import woldan.chloris.core.ChlorisConfig;
import woldan.chloris.core.Dish;
import woldan.chloris.core.KitchenRules;
import woldan.chloris.platform.ChlorisVersionBridge;
import woldan.chloris.platform.GardenTab;
import woldan.chloris.registry.ChlorisFoods;
import woldan.chloris.registry.ChlorisSounds;
import woldan.chloris.registry.ChlorisTags;

public final class CezveBlock extends KitchenBlock {
    public static final IntegerProperty FILL = IntegerProperty.create("fill", 0, KitchenRules.CEZVE_LAST);
    private static final VoxelShape SHAPE = box(5, 0, 5, 11, 6, 11);

    public CezveBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FILL, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(FILL);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    /** Whether the cezve at this place stands on something hot. */
    public static boolean heated(BlockGetter level, BlockPos pos) {
        BlockState below = level.getBlockState(pos.below());
        return hot(below) || below.is(ChlorisTags.HOT_SAND) && hot(level.getBlockState(pos.below(2)));
    }

    private static boolean hot(BlockState state) {
        return state.is(ChlorisTags.HOT_PLATES) && (!state.hasProperty(BlockStateProperties.LIT) || state.getValue(BlockStateProperties.LIT));
    }

    @Override
    protected boolean touched(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, ItemStack stack) {
        int fill = state.getValue(FILL);
        boolean bottle = fill == 0 && ChlorisVersionBridge.isWaterBottle(stack);
        // A bucket hardly notices the sip that fits into a cezve
        boolean water = bottle || fill == 0 && stack.is(Items.WATER_BUCKET);
        boolean coffee = fill == KitchenRules.CEZVE_WATER && stack.is(ChlorisFoods.ROASTED_COFFEE.get());
        boolean cup = KitchenRules.cups(fill) > 0 && stack.is(ChlorisFoods.TEA_CUP.get());
        if (!water && !coffee && !cup) {
            return false;
        }
        if (level instanceof ServerLevel server) {
            level.setBlock(pos, state.setValue(FILL, cup ? KitchenRules.poured(fill, KitchenRules.CEZVE_LAST) : fill + 1), 3);
            if (bottle) {
                swap(player, stack, new ItemStack(Items.GLASS_BOTTLE), false);
            } else if (cup) {
                swap(player, stack, new ItemStack(ChlorisFoods.of(Dish.TURKISH_COFFEE)), true);
                GardenTab.done(player, "coffee");
            } else if (coffee) {
                PlantEffects.take(player, stack);
                server.scheduleTick(pos, this, KitchenRules.GLANCE);
                GardenTab.done(player, "cezve");
            }
            PlantEffects.play(level, pos, ChlorisSounds.KITCHEN_POUR.get(), 0.6F, coffee ? 1.6F : 1.3F);
        }
        return true;
    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (state.getValue(FILL) != KitchenRules.CEZVE_COFFEE) {
            return;
        }
        if (heated(level, pos) && random.nextInt(KitchenRules.FOAMING) == 0) {
            level.setBlock(pos, state.setValue(FILL, KitchenRules.CEZVE_FOAM), 3);
            PlantEffects.play(level, pos, ChlorisSounds.KITCHEN_FOAM.get(), 0.9F, 1.0F);
        } else {
            level.scheduleTick(pos, this, KitchenRules.GLANCE);
        }
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        int fill = state.getValue(FILL);
        if (fill >= KitchenRules.CEZVE_FOAM || fill > 0 && heated(level, pos)) {
            for (int i = ChlorisConfig.Ambience.grains(random.nextDouble()); i > 0; i--) {
                level.addParticle(ChlorisVersionBridge.dust(0xEDE6DE, 0.3F + random.nextFloat() * 0.25F), pos.getX() + 0.4 + random.nextDouble() * 0.2,
                        pos.getY() + 0.42, pos.getZ() + 0.4 + random.nextDouble() * 0.2, 0.0, 0.3, 0.0);
            }
        }
    }
}
