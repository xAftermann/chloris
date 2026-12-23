/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * A flower that only stands there, some with a light and drifting pollen.
 * In: its line in Flora. Out: a cross of two pictures with a small outline.
 * INVARIANT: the outline follows the random offset of the picture, both come from the same place.
 */
package woldan.chloris.block;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import woldan.chloris.core.Flora;
import woldan.chloris.platform.ChlorisVersionBridge;
import woldan.chloris.platform.PlantBlock;

public class SmallFlowerBlock extends PlantBlock {
    private final VoxelShape shape;

    public SmallFlowerBlock(Flora flora, Properties properties) {
        super(flora, properties);
        shape = flora.kind == Flora.Kind.CARPET ? box(1, 0, 1, 15, 3, 15) : box(4, 0, 4, 12, 13, 12);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        if (flora.kind == Flora.Kind.CARPET) {
            return shape;
        }
        Vec3 offset = ChlorisVersionBridge.offset(state, level, pos);
        return shape.move(offset.x, offset.y, offset.z);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (flora.pollen >= 0 && random.nextInt(9) == 0) {
            PlantEffects.drift(level, pos, random, flora.pollen, 0.5);
        }
    }
}
