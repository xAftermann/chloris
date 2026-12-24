/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * The low table with its copper tray. Four plates fit on it, everybody eats from it with an empty hand.
 * In: food and drinks of any mod, clicks. Out: a laid table and full guests.
 * INVARIANT: a click means the plate nearest to the point it hit, a held click eats bite after bite.
 * INVARIANT: the plates belong to an entity/LaidTable, the block itself has no state.
 */
package woldan.chloris.block;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import woldan.chloris.core.KitchenRules;
import woldan.chloris.entity.LaidTable;
import woldan.chloris.platform.ChlorisVersionBridge;
import woldan.chloris.platform.HandBlock;

public final class SofraBlock extends HandBlock {
    /** The top of the tray. */
    public static final double TOP = 6.0 / 16.0;
    private static final VoxelShape SHAPE = Shapes.or(box(3, 0, 3, 13, 5, 13), box(0, 5, 0, 16, 6, 16));

    public SofraBlock(Properties properties) {
        super(properties);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    /** The plates in the order a player means them. */
    private static int[] meant(Player player, BlockPos pos) {
        Vec3 at = player.pick(8.0, 1.0F, false) instanceof BlockHitResult hit && hit.getBlockPos().equals(pos) ? hit.getLocation() : player.position();
        return KitchenRules.nearest(at.x - pos.getX() - 0.5, at.z - pos.getZ() - 0.5);
    }

    @Override
    protected boolean touched(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, ItemStack stack) {
        LaidTable table = LaidTable.at(level, pos);
        int[] meant = meant(player, pos);
        if (ChlorisVersionBridge.eatable(stack)) {
            int free = table == null ? meant[0] : table.free(meant);
            if (free >= 0 && level instanceof ServerLevel server) {
                (table == null ? LaidTable.lay(server, pos, TOP) : table).serve(free, stack.copyWithCount(1));
                PlantEffects.take(player, stack);
            }
            // At a full table the food in the hand is simply eaten
            return free >= 0;
        }
        if (!stack.isEmpty() || hand != InteractionHand.MAIN_HAND || table == null) {
            return false;
        }
        int seat = table.full(meant);
        if (seat >= 0 && level instanceof ServerLevel) {
            if (player.isSecondaryUseActive()) {
                if (table.eaten(seat) == 0) {
                    table.back(player, seat);
                }
            } else {
                table.bite(player, seat);
            }
        }
        return seat >= 0;
    }
}
