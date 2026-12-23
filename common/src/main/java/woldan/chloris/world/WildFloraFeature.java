/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * Puts the wild plants into new chunks, all of them in one feature.
 * In: core.WildFlora with its config weights and the biome tags chloris:habitat/*. Out: patches of plants.
 * One feature instead of one per plant: data packs cannot bring it into a wrong order, and a weight in the config counts
 * from the next chunk on.
 * INVARIANT: nothing is written further than 7 blocks from a place inside of the own chunk.
 * INVARIANT: every plant is only placed where canSurvive agrees, so nothing pops off with the first block update.
 */
package woldan.chloris.world;

import java.util.EnumMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.VineBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.material.Fluids;
import woldan.chloris.block.CurtainBlock;
import woldan.chloris.core.Crop;
import woldan.chloris.core.Flora;
import woldan.chloris.core.WildFlora;
import woldan.chloris.platform.CropBase;
import woldan.chloris.registry.ChlorisBlocks;
import woldan.chloris.registry.ChlorisCrops;
import woldan.chloris.registry.ChlorisRegistry;
import woldan.chloris.registry.ChlorisTags;

public final class WildFloraFeature extends Feature<NoneFeatureConfiguration> {
    public static final String PATH = "wild_flora";
    private static final Map<WildFlora.Habitat, TagKey<Biome>> TAGS = new EnumMap<>(WildFlora.Habitat.class);

    static {
        for (WildFlora.Habitat habitat : WildFlora.Habitat.values()) {
            TAGS.put(habitat, ChlorisTags.habitat(habitat));
        }
    }

    public WildFloraFeature() {
        super(NoneFeatureConfiguration.CODEC);
    }

    public static void add() {
        ChlorisRegistry.add(Registries.FEATURE, PATH, key -> new WildFloraFeature());
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos corner = context.origin();
        boolean any = false;
        for (WildFlora.Wild wild : WildFlora.ALL) {
            for (int i = wild.patches(random.nextDouble()); i > 0; i--) {
                BlockPos start = start(level, random, corner, wild.place());
                if (start != null && level.getBiome(start).is(TAGS.get(wild.habitat()))) {
                    any |= patch(level, random, start, wild);
                }
            }
        }
        return any;
    }

    private static BlockPos surface(WorldGenLevel level, Heightmap.Types kind, int x, int z) {
        return new BlockPos(x, level.getHeight(kind, x, z), z);
    }

    /** The middle of a patch, null when there is no place for one. */
    private static BlockPos start(WorldGenLevel level, RandomSource random, BlockPos corner, WildFlora.Place place) {
        int x = (corner.getX() & ~15) + random.nextInt(16);
        int z = (corner.getZ() & ~15) + random.nextInt(16);
        if (place != WildFlora.Place.FLOOR && place != WildFlora.Place.CEILING) {
            return surface(level, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
        }
        // Caves and the Nether: go down a random column until there is air with something solid at its end
        boolean nether = level.getLevel().dimensionType().hasCeiling();
        int top = nether ? 118 : Math.min(60, level.getHeight(Heightmap.Types.OCEAN_FLOOR, x, z) - 6);
        int low = nether ? 32 : corner.getY() + 6;
        if (top <= low) {
            return null;
        }
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos(x, low + random.nextInt(top - low), z);
        int step = place == WildFlora.Place.FLOOR ? -1 : 1;
        for (int i = 0; i < 24 && pos.getY() > low && pos.getY() < top; i++, pos.move(0, step, 0)) {
            if (level.isEmptyBlock(pos) && !level.isEmptyBlock(pos.offset(0, step, 0))) {
                return pos.immutable();
            }
        }
        return null;
    }

    private static boolean patch(WorldGenLevel level, RandomSource random, BlockPos start, WildFlora.Wild wild) {
        BlockState state = wild.plant() instanceof Crop crop ? ChlorisCrops.block(crop).defaultBlockState().setValue(CropBase.STEP, Crop.OLDEST)
                : ChlorisBlocks.of((Flora) wild.plant()).defaultBlockState();
        int reach = wild.spread();
        int done = 0;
        for (int i = 0; i < wild.tries(); i++) {
            // The difference of two numbers lies near the middle more often, so a patch thins out to its rim
            BlockPos pos = start.offset(random.nextInt(reach + 1) - random.nextInt(reach + 1), 0,
                    random.nextInt(reach + 1) - random.nextInt(reach + 1));
            done += switch (wild.place()) {
                case GROUND -> stand(level, surface(level, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, pos.getX(), pos.getZ()), state);
                case WATER -> stand(level, surface(level, Heightmap.Types.WORLD_SURFACE, pos.getX(), pos.getZ()), state);
                case SHALLOW -> shallow(level, pos, state);
                case HANGING -> hang(level, random, below(level, pos), state);
                case WALL -> climb(level, random, pos, state);
                case FLOOR -> stand(level, settle(level, pos, -1), state);
                case CEILING -> hang(level, random, settle(level, pos, 1), state);
            } ? 1 : 0;
        }
        return done > 0;
    }

    /** Moves up or down by a few blocks until the place is free and has a neighbor in that direction. */
    private static BlockPos settle(WorldGenLevel level, BlockPos pos, int step) {
        for (int i = 4; i >= -4; i--) {
            BlockPos here = pos.offset(0, -step * i, 0);
            if (level.isEmptyBlock(here) && !level.isEmptyBlock(here.offset(0, step, 0))) {
                return here;
            }
        }
        return pos;
    }

    private static boolean stand(WorldGenLevel level, BlockPos pos, BlockState state) {
        if (!level.isEmptyBlock(pos) || !state.canSurvive(level, pos)) {
            return false;
        }
        if (state.getBlock() instanceof DoublePlantBlock) {
            if (!level.isEmptyBlock(pos.above())) {
                return false;
            }
            DoublePlantBlock.placeAt(level, state, pos, 2);
            return true;
        }
        return level.setBlock(pos, state, 2);
    }

    /** Cattails stand in one block of water or right beside it. */
    private static boolean shallow(WorldGenLevel level, BlockPos pos, BlockState state) {
        BlockPos floor = surface(level, Heightmap.Types.OCEAN_FLOOR, pos.getX(), pos.getZ());
        if (!level.getFluidState(floor).is(Fluids.WATER)) {
            return state.getBlock() instanceof DoublePlantBlock && level.isEmptyBlock(floor) && nearWater(level, floor.below()) && stand(level, floor, state);
        }
        if (!level.getBlockState(floor).is(Blocks.WATER) || !level.isEmptyBlock(floor.above()) || !state.canSurvive(level, floor)) {
            return false;
        }
        if (!(state.getBlock() instanceof DoublePlantBlock)) {
            return level.setBlock(floor, state, 2);
        }
        DoublePlantBlock.placeAt(level, state, floor, 2);
        return true;
    }

    private static boolean nearWater(WorldGenLevel level, BlockPos ground) {
        for (Direction side : Direction.Plane.HORIZONTAL) {
            if (level.getFluidState(ground.relative(side)).is(Fluids.WATER)) {
                return true;
            }
        }
        return false;
    }

    /** The first free place below leaves, seen from the ground. */
    private static BlockPos below(WorldGenLevel level, BlockPos pos) {
        BlockPos ground = surface(level, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, pos.getX(), pos.getZ());
        for (int i = 2; i < 20; i++) {
            if (level.getBlockState(ground.above(i + 1)).is(BlockTags.LEAVES) && level.isEmptyBlock(ground.above(i))) {
                return ground.above(i);
            }
        }
        return ground;
    }

    private static boolean hang(WorldGenLevel level, RandomSource random, BlockPos top, BlockState state) {
        if (!level.isEmptyBlock(top) || !state.canSurvive(level, top)) {
            return false;
        }
        int length = 1 + random.nextInt(3);
        // The last piece stays clear of the ground
        while (length > 1 && !(level.isEmptyBlock(top.below(length - 1)) && level.isEmptyBlock(top.below(length)))) {
            length--;
        }
        for (int i = 0; i < length; i++) {
            level.setBlock(top.below(i), state.setValue(CurtainBlock.TIP, i == length - 1), 2);
        }
        return true;
    }

    /** Ivy on the trunks of trees. */
    private static boolean climb(WorldGenLevel level, RandomSource random, BlockPos pos, BlockState state) {
        BlockPos ground = surface(level, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, pos.getX(), pos.getZ());
        boolean any = false;
        for (Direction side : Direction.Plane.HORIZONTAL) {
            int height = 1 + random.nextInt(5);
            for (int i = 0; i < height; i++) {
                BlockPos here = ground.above(i);
                BlockState wall = level.getBlockState(here.relative(side));
                if (!level.isEmptyBlock(here) || !wall.is(BlockTags.LOGS)) {
                    break;
                }
                any |= level.setBlock(here, state.setValue(VineBlock.getPropertyForFace(side), true), 2);
            }
        }
        return any;
    }
}
