/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * Boils tea for the whole table: water, glowing coal, tea leaves, and after a while six glasses.
 * In: a water bucket, coal, tea leaves and empty glasses, in this order. Out: glasses of tea.
 * INVARIANT: everything it holds is the state, see core/KitchenRules. There is no block entity.
 */
package woldan.chloris.block;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.ItemTags;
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
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import woldan.chloris.core.ChlorisConfig;
import woldan.chloris.core.Crop;
import woldan.chloris.core.Dish;
import woldan.chloris.core.KitchenRules;
import woldan.chloris.platform.ChlorisVersionBridge;
import woldan.chloris.platform.GardenTab;
import woldan.chloris.registry.ChlorisCrops;
import woldan.chloris.registry.ChlorisFoods;
import woldan.chloris.registry.ChlorisSounds;

public final class SamovarBlock extends KitchenBlock {
    public static final IntegerProperty FILL = IntegerProperty.create("fill", 0, KitchenRules.SAMOVAR_LAST);
    private static final VoxelShape SHAPE = box(4, 0, 4, 12, 14.4, 12);

    public SamovarBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FILL, 0));
    }

    public static int light(BlockState state) {
        return state.getValue(FILL) >= KitchenRules.SAMOVAR_FIRE ? 6 : 0;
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

    @Override
    protected boolean touched(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, ItemStack stack) {
        int fill = state.getValue(FILL);
        boolean water = fill == 0 && stack.is(Items.WATER_BUCKET);
        boolean coal = fill == KitchenRules.SAMOVAR_WATER && stack.is(ItemTags.COALS);
        boolean leaves = fill == KitchenRules.SAMOVAR_FIRE && stack.is(ChlorisCrops.fruit(Crop.TEA));
        boolean glass = KitchenRules.glasses(fill) > 0 && stack.is(ChlorisFoods.TEA_GLASS.get());
        if (!water && !coal && !leaves && !glass) {
            return false;
        }
        if (level instanceof ServerLevel server) {
            level.setBlock(pos, state.setValue(FILL, glass ? KitchenRules.poured(fill, KitchenRules.SAMOVAR_LAST) : fill + 1), 3);
            if (water) {
                swap(player, stack, new ItemStack(Items.BUCKET), false);
            } else if (glass) {
                swap(player, stack, new ItemStack(ChlorisFoods.of(Dish.TURKISH_TEA)), true);
                GardenTab.done(player, "tea");
            } else {
                PlantEffects.take(player, stack);
            }
            if (leaves) {
                server.scheduleTick(pos, this, KitchenRules.DRAWING);
                GardenTab.done(player, "samovar");
            }
            PlantEffects.play(level, pos, coal ? ChlorisSounds.KITCHEN_FIRE.get() : leaves ? ChlorisSounds.KITCHEN_BOIL.get()
                    : ChlorisSounds.KITCHEN_POUR.get(), 0.8F, 1.0F);
        }
        return true;
    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (state.getValue(FILL) == KitchenRules.SAMOVAR_DRAWS) {
            level.setBlock(pos, state.setValue(FILL, KitchenRules.SAMOVAR_FULL), 3);
            PlantEffects.play(level, pos, ChlorisSounds.KITCHEN_BOIL.get(), 0.9F, 1.3F);
        }
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (state.getValue(FILL) >= KitchenRules.SAMOVAR_FIRE) {
            for (int i = ChlorisConfig.Ambience.grains(random.nextDouble()); i > 0; i--) {
                level.addParticle(ChlorisVersionBridge.dust(0xF2F2F6, 0.4F + random.nextFloat() * 0.3F), pos.getX() + 0.45 + random.nextDouble() * 0.1,
                        pos.getY() + 1.0, pos.getZ() + 0.24 + random.nextDouble() * 0.1, 0.0, 0.4, 0.0);
            }
            if (random.nextInt(24) == 0) {
                level.playLocalSound(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, ChlorisSounds.KITCHEN_BOIL.get(),
                        net.minecraft.sounds.SoundSource.BLOCKS, 0.35F, 0.9F + random.nextFloat() * 0.2F, false);
            }
        }
    }
}
