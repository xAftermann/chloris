/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * Worm soil: which blocks take a worm, how plants above them grow faster and what a harvest gives.
 * In: worms, random ticks of farmland, broken blocks and one step per second. Out: growth, drops and marks for the screen.
 * INVARIANT: the soil block itself stays what it was, so every crop of every mod keeps standing on it.
 * INVARIANT: growth is only more random ticks. Whatever a plant does with one, light and water included, stays its own business.
 * INVARIANT: chunks that do not tick are skipped, nothing here loads a chunk.
 */
package woldan.chloris.world;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.AABB;
import woldan.chloris.core.ChlorisConfig;
import woldan.chloris.core.Comfort;
import woldan.chloris.core.SoilCode;
import woldan.chloris.core.WormLedger;
import woldan.chloris.core.WormRules;
import woldan.chloris.entity.EarthwormEntity;
import woldan.chloris.entity.SoilMark;
import woldan.chloris.platform.ChlorisVersionBridge;
import woldan.chloris.platform.WorldRules;
import woldan.chloris.platform.WormStore;
import woldan.chloris.registry.ChlorisEffects;
import woldan.chloris.registry.ChlorisEntities;
import woldan.chloris.registry.ChlorisItems;
import woldan.chloris.registry.ChlorisTags;

public final class WormSoil {
    private static final int CHECKS = 8;
    private static final int TALLEST = 24;

    private WormSoil() {
    }

    private static long chunk(BlockPos pos) {
        return ChunkPos.asLong(pos);
    }

    public static boolean fertile(ServerLevel level, BlockPos pos) {
        return WormStore.of(level).ledger.end(chunk(pos), pos.asLong()) > level.getGameTime();
    }

    /** Ticks for which the soil stays fertile, 0 for common soil. */
    public static long left(ServerLevel level, BlockPos pos) {
        return Math.max(0, WormStore.of(level).ledger.end(chunk(pos), pos.asLong()) - level.getGameTime());
    }

    /** Whether a worm would dig itself in here and help. */
    public static boolean accepts(ServerLevel level, BlockPos pos) {
        if (!ChlorisConfig.Worms.ENABLED.get() || !level.getBlockState(pos).is(ChlorisTags.WORM_SOIL)) {
            return false;
        }
        WormLedger ledger = WormStore.of(level).ledger;
        WormLedger.Patch patch = ledger.chunks().get(chunk(pos));
        long end = ledger.end(chunk(pos), pos.asLong());
        return (end > 0 || patch == null || patch.size() < SoilCode.MOST)
                && WormRules.hungry(level.getGameTime(), end, perWorm(), ChlorisConfig.fertileTicks());
    }

    private static long perWorm() {
        return ChlorisConfig.Worms.MINUTES.asInt() * 1200L;
    }

    /** One worm for this soil. False when it does not want one. */
    public static boolean feed(ServerLevel level, BlockPos pos) {
        if (!accepts(level, pos)) {
            return false;
        }
        WormStore store = WormStore.of(level);
        store.ledger.put(chunk(pos), pos.asLong(), WormRules.feed(level.getGameTime(), store.ledger.end(chunk(pos), pos.asLong()),
                perWorm(), ChlorisConfig.fertileTicks()));
        store.setDirty();
        return true;
    }

    public static void forget(ServerLevel level, BlockPos pos) {
        WormStore store = WormStore.of(level);
        if (store.ledger.remove(chunk(pos), pos.asLong())) {
            store.setDirty();
        }
    }

    // ---------------------------------------------------------------- one step per second

    static void step(ServerLevel level) {
        WormStore store = WormStore.of(level);
        if (store.ledger.chunks().isEmpty() && store.marks.isEmpty()) {
            return;
        }
        if (store.ledger.expire(level.getGameTime())) {
            store.setDirty();
        }
        RandomSource random = level.getRandom();
        int speed = WorldRules.tickSpeed(level);
        double multiplier = ChlorisConfig.Worms.ENABLED.get() ? ChlorisConfig.Worms.GROWTH.get() : 1.0;
        List<BlockPos> gone = new ArrayList<>();
        List<BlockPos> grow = new ArrayList<>();
        for (Map.Entry<Long, WormLedger.Patch> entry : store.ledger.chunks().entrySet()) {
            long chunk = entry.getKey();
            if (!level.shouldTickBlocksAt(chunk) || !level.getChunkSource().hasChunk(ChunkPos.getX(chunk), ChunkPos.getZ(chunk))) {
                continue;
            }
            WormLedger.Patch patch = entry.getValue();
            for (int i = Math.min(CHECKS, patch.size()); i > 0; i--) {
                BlockPos pos = BlockPos.of(patch.pick(random.nextDouble()));
                if (!level.getBlockState(pos).is(ChlorisTags.WORM_SOIL)) {
                    gone.add(pos);
                }
            }
            for (int i = WormRules.boosts(patch.size(), multiplier, speed, random.nextDouble()); i > 0; i--) {
                grow.add(BlockPos.of(patch.pick(random.nextDouble())));
            }
            mark(level, store, chunk, patch);
        }
        store.marks.entrySet().removeIf(entry -> {
            boolean over = !store.ledger.chunks().containsKey(entry.getKey());
            if (over) {
                entry.getValue().discard();
            }
            return over || entry.getValue().isRemoved();
        });
        // A growing plant may break blocks, so nothing walks over the ledger any more
        gone.forEach(pos -> forget(level, pos));
        grow.forEach(pos -> grow(level, pos, random));
    }

    private static void mark(ServerLevel level, WormStore store, long chunk, WormLedger.Patch patch) {
        SoilMark mark = store.marks.get(chunk);
        if (mark == null || mark.isRemoved()) {
            BlockPos first = BlockPos.of(patch.pick(0.0));
            mark = new SoilMark(ChlorisEntities.SOIL_MARK.get(), level);
            mark.setPos(ChunkPos.getX(chunk) * 16 + 8.0, first.getY() + 1.0, ChunkPos.getZ(chunk) * 16 + 8.0);
            if (!level.addFreshEntity(mark)) {
                return;
            }
            store.marks.put(chunk, mark);
        }
        if (mark.version != patch.version()) {
            StringBuilder text = new StringBuilder();
            for (long soil : patch.soils()) {
                BlockPos pos = BlockPos.of(soil);
                SoilCode.write(text, pos.getX(), pos.getY(), pos.getZ());
            }
            mark.soils(text.toString());
            mark.version = patch.version();
        }
    }

    // ---------------------------------------------------------------- growth

    /** One more random tick for the plant above a soil. */
    public static void grow(ServerLevel level, BlockPos soil, RandomSource random) {
        BlockPos plant = plant(level, soil, random);
        if (plant != null) {
            level.getBlockState(plant).randomTick(level, plant, random);
        }
    }

    /** The part of the plant that grows: the tip of a cane, a pod at a trunk, or simply the block above. */
    static BlockPos plant(ServerLevel level, BlockPos soil, RandomSource random) {
        BlockPos.MutableBlockPos pos = soil.mutable().move(Direction.UP);
        BlockState first = level.getBlockState(pos);
        if (first.is(BlockTags.LOGS)) {
            // Pods hang at any height, one roll picks the place
            pos.move(0, random.nextInt(4), 0).move(Direction.Plane.HORIZONTAL.getRandomDirection(random));
            BlockState pod = level.getBlockState(pos);
            return pod.is(Blocks.COCOA) && pod.isRandomlyTicking() ? pos.immutable() : null;
        }
        BlockPos found = null;
        BlockState state = first;
        for (int i = 0; i < TALLEST && !state.isAir(); i++) {
            if (state.isRandomlyTicking() && grows(state)) {
                found = pos.immutable();
            }
            pos.move(Direction.UP);
            BlockState next = level.getBlockState(pos);
            if (!next.is(state.getBlock()) && !(state.is(Blocks.BAMBOO_SAPLING) && next.is(Blocks.BAMBOO))) {
                break;
            }
            state = next;
        }
        return found;
    }

    private static boolean grows(BlockState state) {
        return !state.is(ChlorisTags.WORM_SOIL) && (state.getBlock() instanceof BonemealableBlock || state.is(ChlorisTags.WORM_FED));
    }

    /** Farmland asks before it dries out. True when the worms keep it as it is. */
    public static boolean holdsWater(ServerLevel level, BlockPos pos, RandomSource random) {
        return ChlorisConfig.Worms.ENABLED.get() && fertile(level, pos) && !level.isRainingAt(pos.above())
                && WormRules.keepsWater(random.nextDouble());
    }

    // ---------------------------------------------------------------- finds

    /** A block was broken by a player who may take its drops. */
    public static void broken(ServerLevel level, Player player, BlockPos pos, BlockState state, BlockEntity entity, ItemStack tool) {
        RandomSource random = level.getRandom();
        if (state.is(ChlorisTags.WORM_SOIL)) {
            forget(level, pos);
        }
        if (ChlorisConfig.Worms.ENABLED.get() && state.is(ChlorisTags.WORM_HOMES)) {
            find(level, pos, tool, random);
        }
        harvested(level, player, pos, state, entity, tool);
    }

    /** Somebody took a ripe crop, by breaking or by picking. Worms and a green thumb add something. */
    public static void harvested(ServerLevel level, Player player, BlockPos pos, BlockState state, BlockEntity entity, ItemStack tool) {
        if (!ripe(state)) {
            return;
        }
        RandomSource random = level.getRandom();
        if (ChlorisVersionBridge.has(player, ChlorisEffects.of(Comfort.GREEN_THUMB)) && random.nextDouble() < Comfort.BONUS) {
            bonus(level, player, pos, state, entity, tool);
        }
        BlockPos soil = pos.below();
        if (ChlorisConfig.Worms.ENABLED.get() && fertile(level, soil)) {
            if (random.nextDouble() < ChlorisConfig.Worms.BONUS_YIELD.get()) {
                bonus(level, player, pos, state, entity, tool);
            }
            if (level.getBlockState(soil).is(Blocks.FARMLAND) && random.nextDouble() < ChlorisConfig.Worms.TRUFFLE.get()) {
                Block.popResource(level, pos, new ItemStack(ChlorisItems.GARDEN_TRUFFLE.get()));
            }
        }
    }

    private static void bonus(ServerLevel level, Player player, BlockPos pos, BlockState state, BlockEntity entity, ItemStack tool) {
        List<ItemStack> drops = new ArrayList<>(Block.getDrops(state, level, pos, entity, player, tool));
        drops.removeIf(ItemStack::isEmpty);
        if (!drops.isEmpty()) {
            Block.popResource(level, pos, drops.get(level.getRandom().nextInt(drops.size())).copyWithCount(1));
        }
    }

    /** Every crop, also of other mods, tells its growth by a number called age. */
    private static boolean ripe(BlockState state) {
        for (Property<?> property : state.getProperties()) {
            if (property instanceof IntegerProperty age && age.getName().equals("age")) {
                return WormRules.ripe(state.getValue(age), age.getPossibleValues().stream().mapToInt(i -> i).max().orElse(0));
            }
        }
        return false;
    }

    /** Dirt or grass became farmland. */
    public static void tilled(ServerLevel level, BlockPos pos, ItemStack tool) {
        if (ChlorisConfig.Worms.ENABLED.get()) {
            find(level, pos.above(), tool, level.getRandom());
        }
    }

    private static void find(ServerLevel level, BlockPos pos, ItemStack tool, RandomSource random) {
        if (random.nextDouble() < WormRules.wormChance(ChlorisConfig.Worms.TILLING.get(), level.isRainingAt(pos.above()),
                WorldRules.fortune(level, tool))) {
            Block.popResource(level, pos, new ItemStack(ChlorisItems.EARTHWORM.get()));
        }
    }

    /** A full composter always holds a worm or two. */
    public static void composted(ServerLevel level, BlockPos pos) {
        if (ChlorisConfig.Worms.ENABLED.get()) {
            Block.popResource(level, pos.above(), new ItemStack(ChlorisItems.EARTHWORM.get(), 1 + level.getRandom().nextInt(2)));
        }
    }

    /** A dropped worm looks for soil by itself. Only one that a player threw away, finds stay on the ground. */
    public static void dropped(ServerLevel level, ItemEntity item) {
        if (item.tickCount < 10 || item.tickCount % 10 != 0 || !item.onGround() || !item.getItem().is(ChlorisItems.EARTHWORM.get())
                || !(item.getOwner() instanceof Player)) {
            return;
        }
        BlockPos soil = BlockPos.containing(item.getX(), item.getY() - 0.1, item.getZ());
        if (accepts(level, soil) && level.getEntitiesOfClass(EarthwormEntity.class, new AABB(soil).inflate(0.0, 1.0, 0.0)).isEmpty()) {
            EarthwormEntity.place(level, soil, item.getX(), item.getZ(), true).from(item.getOwner());
            ItemStack rest = item.getItem().copy();
            rest.shrink(1);
            if (rest.isEmpty()) {
                item.discard();
            } else {
                item.setItem(rest);
            }
        }
    }
}
