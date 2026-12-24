/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * Tries the plants out in a running server: places them, breaks them, feeds them and looks for them in new chunks.
 * In: a server. Out: lines with [probe] in the log, "bad" for every mistake and "[probe] done" at the end.
 * tools/smoke.py --probe copies this file into the build of a target. It is never part of a jar.
 * INVARIANT: the worker thread only waits. Everything that touches the world runs on the server thread.
 */
package woldan.chloris;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.VineBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import woldan.chloris.block.*;
import woldan.chloris.core.Dish;
import woldan.chloris.core.Flora;
import woldan.chloris.core.TrapPhase;
import woldan.chloris.core.WildFlora;
import woldan.chloris.registry.ChlorisBlocks;
import woldan.chloris.registry.ChlorisItems;
import woldan.chloris.registry.ChlorisTags;

public final class Probe {
    private static int bad;
    private static int good;
    public static volatile boolean finished;
    private static MinecraftServer server;

    private Probe() {
    }

    /** Waits for the server and runs everything. wild also generates chunks in every habitat. */
    public static void start(Supplier<MinecraftServer> source, boolean wild) {
        Thread thread = new Thread(() -> {
            try {
                while ((server = source.get()) == null || !server.isReady()) {
                    Thread.sleep(200);
                }
                run(wild);
            } catch (Throwable e) {
                bad++;
                Chloris.LOG.error("[probe] bad, stopped", e);
            }
            Chloris.LOG.info("[probe] done, {} good, {} bad", good, bad);
            finished = true;
        }, "probe");
        thread.setDaemon(true);
        thread.start();
    }

    static void on(Runnable task) {
        server.submit(task).join();
    }

    static void check(boolean right, String what) {
        if (right) {
            good++;
        } else {
            bad++;
            Chloris.LOG.error("[probe] bad: {}", what);
        }
    }

    /** Gives the world up to eight seconds to do something by itself. */
    static void within(String what, BooleanSupplier test) throws InterruptedException {
        within(what, 8, test);
    }

    static void within(String what, int seconds, BooleanSupplier test) throws InterruptedException {
        boolean[] done = {false};
        for (int i = 0; i < seconds * 5 && !done[0]; i++) {
            Thread.sleep(200);
            on(() -> done[0] = test.getAsBoolean());
        }
        check(done[0], what);
    }

    private static BlockState ground(Flora flora) {
        return (switch (flora.soil) {
            case ARID -> Blocks.SAND;
            case NETHER -> Blocks.NETHERRACK;
            case END -> Blocks.END_STONE;
            case CAVE -> Blocks.STONE;
            case WATER -> Blocks.WATER;
            default -> Blocks.DIRT;
        }).defaultBlockState();
    }

    /** Puts a plant on its soil, or below its ceiling, without waking up the neighbors. */
    public static void put(ServerLevel level, BlockPos pos, BlockState state, Flora flora) {
        level.setBlock(pos.below(), ground(flora), 2);
        if (flora.soil == Flora.Soil.CEILING) {
            level.setBlock(pos.above(), Blocks.STONE.defaultBlockState(), 2);
        } else if (flora.soil == Flora.Soil.WALL) {
            level.setBlock(pos.south(), Blocks.STONE.defaultBlockState(), 2);
            state = state.setValue(VineBlock.SOUTH, true);
        }
        if (state.getBlock() instanceof DoublePlantBlock) {
            DoublePlantBlock.placeAt(level, state, pos, 2);
        } else {
            level.setBlock(pos, state, 2);
        }
    }

    static List<ItemStack> drops(ServerLevel level, BlockPos pos, Item tool) {
        return Block.getDrops(level.getBlockState(pos), level, pos, null, null, new ItemStack(tool));
    }

    static boolean has(List<ItemStack> drops, Item item) {
        return drops.stream().anyMatch(stack -> stack.is(item));
    }

    private static void run(boolean wild) throws InterruptedException {
        ServerLevel level = server.overworld();
        // High in the air, away from everything the world has made
        BlockPos base = new BlockPos(8, 200, 8);
        on(() -> {
            for (int x = 0; x < 2; x++) {
                for (int z = 0; z < 2; z++) {
                    level.setChunkForced(x, z, true);
                    level.getChunk(x, z);
                }
            }
            tags(level);
            for (Flora flora : Flora.values()) {
                plant(level, base, flora);
            }
            recipes();
        });
        living(level);
        LifeProbe.run(server, level);
        FoodProbe.run(server, level);
        TableProbe.run(level);
        if (wild) {
            for (WildFlora.Habitat habitat : WildFlora.Habitat.values()) {
                on(() -> wild(habitat));
            }
        }
    }

    private static void tags(ServerLevel level) {
        for (Flora flora : Flora.values()) {
            if (flora.soil.ordinal() < Flora.Soil.WATER.ordinal()) {
                check(ground(flora).is(woldan.chloris.platform.PlantBlock.soil(flora)), "soil of " + flora.path);
            }
        }
        // The loader has to put the feature into every biome of the tag
        var feature = woldan.chloris.platform.ChlorisVersionBridge.key(Registries.PLACED_FEATURE, "wild_flora");
        int biomes = 0;
        //? if >=1.21.2
        var registry = level.registryAccess().lookupOrThrow(Registries.BIOME);
        //? else
        //~ var registry = level.registryAccess().registryOrThrow(Registries.BIOME);
        //? end
        for (Holder<net.minecraft.world.level.biome.Biome> biome : registry.getTagOrEmpty(woldan.chloris.platform.ChlorisVersionBridge.tag(Registries.BIOME, "has_wild_flora"))) {
            biomes++;
            check(biome.value().getGenerationSettings().features().stream().flatMap(step -> step.stream()).anyMatch(f -> f.is(feature)), "no plants in " + biome);
        }
        check(biomes > 35, "only " + biomes + " biomes");
        check(EntityType.BEE.is(ChlorisTags.INSECTS), "bee is no insect");
        check(new ItemStack(Items.BEEF).is(ChlorisTags.SNAP_BLOOM_FOOD) && new ItemStack(Items.SPIDER_EYE).is(ChlorisTags.SNAP_BLOOM_FOOD), "snap bloom food");
        check(BuiltInRegistries.ITEM.getTagOrEmpty(ChlorisTags.SNAP_BLOOM_GIFTS).iterator().hasNext(), "snap bloom gifts");
        check(ChlorisBlocks.of(Flora.MARIGOLD).defaultBlockState().is(net.minecraft.tags.BlockTags.FLOWERS), "marigold is no flower");
        check(ChlorisBlocks.of(Flora.FLOWERING_IVY).defaultBlockState().is(net.minecraft.tags.BlockTags.CLIMBABLE), "ivy cannot be climbed");
    }

    private static void plant(ServerLevel level, BlockPos pos, Flora flora) {
        Block block = ChlorisBlocks.of(flora);
        for (BlockState state : block.getStateDefinition().getPossibleStates()) {
            if (!(block instanceof VineBlock || block instanceof DoublePlantBlock)) {
                put(level, pos, state, flora);
                BlockState there = level.getBlockState(pos);
                check(there == state && there.canSurvive(level, pos), flora.path + " cannot stand as " + state);
                there.getShape(level, pos);
            }
        }
        put(level, pos, block.defaultBlockState(), flora);
        check(level.getBlockState(pos).is(block) && level.getBlockState(pos).canSurvive(level, pos), flora.path + " cannot stand");
        check(has(drops(level, pos, Items.SHEARS), block.asItem()), flora.path + " drops nothing with shears");
        boolean torn = flora.kind == Flora.Kind.CURTAIN || flora.kind == Flora.Kind.IVY;
        check(torn != has(drops(level, pos, Items.AIR), block.asItem()), flora.path + " drops the wrong thing by hand");
        check(block.defaultBlockState().getLightEmission() == (flora == Flora.MOONBLOOM ? 0 : flora.light), flora.path + " has the wrong light");
        // Without soil it has to fall, with an update as a player would cause it
        BlockPos holder = flora.soil == Flora.Soil.CEILING ? pos.above() : flora.soil == Flora.Soil.WALL ? pos.south() : pos.below();
        level.setBlock(holder, Blocks.AIR.defaultBlockState(), 3);
        check(!level.getBlockState(pos).is(block), flora.path + " floats");
        if (flora.potted()) {
            level.setBlock(pos, ChlorisBlocks.pot(flora).defaultBlockState(), 2);
            check(has(drops(level, pos, Items.AIR), block.asItem()) && has(drops(level, pos, Items.AIR), Items.FLOWER_POT), "pot of " + flora.path);
        }
        for (int y = -1; y < 3; y++) {
            level.setBlock(pos.above(y), Blocks.AIR.defaultBlockState(), 2);
        }
        level.setBlock(pos.south(), Blocks.AIR.defaultBlockState(), 2);
        level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(pos).inflate(8)).forEach(Entity::discard);
    }

    private static void recipes() {
        //? if >=1.20.2
        long count = server.getRecipeManager().getRecipes().stream().filter(r -> r.toString().contains("chloris:")).count();
        //? else
        //~ long count = server.getRecipeManager().getRecipes().stream().filter(r -> r.getId().getNamespace().equals("chloris")).count();
        //? end
        check(count == Flora.values().length + Dish.values().length + 37, "only " + count + " recipes");
    }

    // ---------------------------------------------------------------- plants that move

    static void ticks(ServerLevel level, BlockPos pos, int count) {
        for (int i = 0; i < count; i++) {
            level.getBlockState(pos).randomTick(level, pos, level.getRandom());
        }
    }

    private static void silverfish(ServerLevel level, BlockPos pos) {
        var fish = new net.minecraft.world.entity.monster.Silverfish(EntityType.SILVERFISH, level);
        fish.setPos(pos.getX() + 0.5, pos.getY() + 0.2, pos.getZ() + 0.5);
        fish.setPersistenceRequired();
        level.addFreshEntity(fish);
    }

    private static void living(ServerLevel level) throws InterruptedException {
        BlockPos trap = new BlockPos(4, 200, 4);
        BlockPos pitcher = trap.east(6);
        BlockPos mimosa = trap.east(12);
        BlockPos puff = trap.south(6);
        BlockPos bell = trap.south(6).east(6);
        BlockPos snap = trap.south(6).east(12);
        BlockPos sundew = trap.south(12);
        on(() -> {
            put(level, trap, ChlorisBlocks.of(Flora.VENUS_FLYTRAP).defaultBlockState(), Flora.VENUS_FLYTRAP);
            put(level, pitcher, ChlorisBlocks.of(Flora.PITCHER_PLANT).defaultBlockState(), Flora.PITCHER_PLANT);
            put(level, mimosa, ChlorisBlocks.of(Flora.TOUCH_ME_NOT).defaultBlockState(), Flora.TOUCH_ME_NOT);
            put(level, puff, ChlorisBlocks.of(Flora.POLLEN_PUFF).defaultBlockState(), Flora.POLLEN_PUFF);
            put(level, bell, ChlorisBlocks.of(Flora.DEW_BELL).defaultBlockState().setValue(DewBellBlock.WATER, 1), Flora.DEW_BELL);
            put(level, snap, ChlorisBlocks.of(Flora.GIANT_SNAP_BLOOM).defaultBlockState(), Flora.GIANT_SNAP_BLOOM);
            put(level, sundew, ChlorisBlocks.of(Flora.SUNDEW).defaultBlockState(), Flora.SUNDEW);
            for (BlockPos pos : List.of(trap, pitcher, mimosa, puff, bell, snap)) {
                silverfish(level, pos);
            }
        });
        within("flytrap does not digest by itself", () -> TrapPhase.of(level.getBlockState(trap).getValue(FlytrapBlock.PHASE)).digesting());
        within("pitcher ignores the insect", () -> level.getBlockState(pitcher).getValue(NepenthesBlock.FLUID) > 0);
        within("snap bloom ignores the insect", () -> level.getBlockState(snap).getValue(SnapBloomBlock.STAGE) == 1);
        within("mimosa does not fold", () -> level.getBlockState(mimosa).getValue(MimosaBlock.FOLDED));
        within("puff does not burst", () -> !level.getBlockState(puff).getValue(PollenPuffBlock.LOADED));
        within("bell does not ring", () -> level.getBlockState(bell).getValue(DewBellBlock.RINGING));
        on(() -> {
            check(level.getEntitiesOfClass(net.minecraft.world.entity.monster.Silverfish.class, new net.minecraft.world.phys.AABB(trap).inflate(1.5)).isEmpty(), "flytrap left the insect alive");
            level.getEntitiesOfClass(net.minecraft.world.entity.monster.Silverfish.class, new net.minecraft.world.phys.AABB(trap).inflate(24)).forEach(Entity::discard);
            for (int i = 0; i < 12 && level.getBlockState(trap).getValue(FlytrapBlock.PHASE) != 0; i++) {
                level.getBlockState(trap).tick(level, trap, level.getRandom());
            }
            check(level.getBlockState(trap).getValue(FlytrapBlock.PHASE) == 0 && level.getBlockState(trap).getValue(FlytrapBlock.DEW), "flytrap leaves no dew");
            ticks(level, pitcher, 200);
            check(level.getBlockState(pitcher).getValue(NepenthesBlock.FLUID) == 3, "pitcher does not fill");
            ticks(level, sundew, 200);
            check(level.getBlockState(sundew).getValue(SundewBlock.RESIN) == 3, "sundew makes no resin");
            ticks(level, puff, 60);
            check(level.getBlockState(puff).getValue(PollenPuffBlock.LOADED), "puff does not load again");
            level.setBlock(bell.below().east(), Blocks.FARMLAND.defaultBlockState(), 2);
            level.setBlock(bell, ChlorisBlocks.of(Flora.DEW_BELL).defaultBlockState().setValue(DewBellBlock.WATER, 1), 2);
            ticks(level, bell, 1);
            check(level.getBlockState(bell.below().east()).getValue(FarmBlock.MOISTURE) == 7, "bell does not water the field");
            BlockPos moon = trap.east(2);
            put(level, moon, ChlorisBlocks.of(Flora.MOONBLOOM).defaultBlockState(), Flora.MOONBLOOM);
            long time = level.getDayTime();
            level.setDayTime(18000);
            ticks(level, moon, 1);
            check(level.getBlockState(moon).getValue(BlockStateProperties.OPEN) && level.getBlockState(moon).getLightEmission() == 9, "moonbloom stays shut at night");
            level.setDayTime(6000);
            ticks(level, moon, 1);
            check(!level.getBlockState(moon).getValue(BlockStateProperties.OPEN), "moonbloom stays open by day");
            level.setDayTime(time);
            hydrangea(level, trap.east(4), Blocks.PODZOL, Flora.BLUE_HYDRANGEA);
            hydrangea(level, trap.east(4), Blocks.CLAY, Flora.PINK_HYDRANGEA);
            BlockPos lavender = trap.south(2);
            put(level, lavender, ChlorisBlocks.of(Flora.LAVENDER).defaultBlockState(), Flora.LAVENDER);
            ((LavenderBlock) ChlorisBlocks.of(Flora.LAVENDER)).performBonemeal(level, level.getRandom(), lavender, level.getBlockState(lavender));
            check(level.getBlockState(lavender).getValue(LavenderBlock.AGE) == 1, "lavender does not grow");
        });
        within("mimosa stays folded", () -> !level.getBlockState(mimosa).getValue(MimosaBlock.FOLDED));
        if (!server.getPlayerList().getPlayers().isEmpty()) {
            on(() -> clicks(level, server.getPlayerList().getPlayers().get(0), trap, pitcher, sundew, snap, bell));
            within("snap bloom does not bloom", () -> level.getBlockState(snap).getValue(SnapBloomBlock.STAGE) == 4);
            on(() -> {
                ServerPlayer player = server.getPlayerList().getPlayers().get(0);
                player.getInventory().clearContent();
                click(level, player, snap, ItemStack.EMPTY);
                check(level.getBlockState(snap).getValue(SnapBloomBlock.STAGE) == 0 && !player.getInventory().isEmpty(), "snap bloom gives no gift");
                player.getInventory().clearContent();
            });
        }
    }

    private static void hydrangea(ServerLevel level, BlockPos pos, Block soil, Flora wanted) {
        put(level, pos, ChlorisBlocks.of(Flora.WHITE_HYDRANGEA).defaultBlockState(), Flora.WHITE_HYDRANGEA);
        level.setBlock(pos.below(), soil.defaultBlockState(), 2);
        ticks(level, pos, 60);
        check(level.getBlockState(pos).is(ChlorisBlocks.of(wanted)), "hydrangea on " + soil + " is no " + wanted.path);
    }

    static void click(ServerLevel level, ServerPlayer player, BlockPos pos, ItemStack stack) {
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        player.gameMode.useItemOn(player, level, player.getMainHandItem(), InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(pos), net.minecraft.core.Direction.UP, pos, false));
    }

    /** Clicks of a real player. */
    private static void clicks(ServerLevel level, ServerPlayer player, BlockPos trap, BlockPos pitcher, BlockPos sundew, BlockPos snap, BlockPos bell) {
        player.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
        player.getInventory().clearContent();
        click(level, player, trap, new ItemStack(Items.GLASS_BOTTLE));
        check(player.getInventory().countItem(ChlorisItems.NUTRIENT_DEW.get()) == 2 && !level.getBlockState(trap).getValue(FlytrapBlock.DEW)
                && player.getInventory().countItem(Items.GLASS_BOTTLE) == 0, "bottle does not take the nutrient dew");
        player.getInventory().clearContent();
        float health = player.getHealth();
        click(level, player, trap, ItemStack.EMPTY);
        check(level.getBlockState(trap).getValue(FlytrapBlock.PHASE) == TrapPhase.MISS_HALF.ordinal() && player.getHealth() == health, "flytrap does not nibble");
        click(level, player, pitcher, new ItemStack(Items.GLASS_BOTTLE));
        check(player.getInventory().countItem(ChlorisItems.PITCHER_NECTAR.get()) == 1 && level.getBlockState(pitcher).getValue(NepenthesBlock.FLUID) == 0, "no pitcher nectar");
        click(level, player, sundew, ItemStack.EMPTY);
        check(player.getInventory().countItem(ChlorisItems.STICKY_DEW_RESIN.get()) > 0 && level.getBlockState(sundew).getValue(SundewBlock.RESIN) == 0, "no resin");
        level.setBlock(bell, ChlorisBlocks.of(Flora.DEW_BELL).defaultBlockState().setValue(DewBellBlock.WATER, 2), 2);
        click(level, player, bell, new ItemStack(Items.GLASS_BOTTLE));
        check(player.getInventory().countItem(ChlorisItems.FRESH_DEW.get()) == 1 && level.getBlockState(bell).getValue(DewBellBlock.WATER) == 1, "no fresh dew");
        BlockPos pear = trap.south(3);
        put(level, pear, ChlorisBlocks.of(Flora.PRICKLY_PEAR).defaultBlockState().setValue(PricklyPearBlock.FRUIT, 2), Flora.PRICKLY_PEAR);
        click(level, player, pear, new ItemStack(Items.SHEARS));
        check(player.getInventory().countItem(ChlorisItems.PRICKLY_PEAR_FRUIT.get()) > 0, "no prickly pear");
        BlockPos pot = trap.south(4);
        level.setBlock(pot, Blocks.FLOWER_POT.defaultBlockState(), 2);
        click(level, player, pot, new ItemStack(ChlorisBlocks.of(Flora.MARIGOLD)));
        check(level.getBlockState(pot).is(ChlorisBlocks.pot(Flora.MARIGOLD)), "marigold does not go into the pot");
        BlockPos lavender = trap.south(2);
        level.setBlock(lavender, ChlorisBlocks.of(Flora.LAVENDER).defaultBlockState(), 2);
        click(level, player, lavender, new ItemStack(ChlorisItems.NUTRIENT_DEW.get()));
        check(level.getBlockState(lavender).getValue(LavenderBlock.AGE) == 1, "nutrient dew is no fertilizer");
        while (level.getBlockState(snap).getValue(SnapBloomBlock.STAGE) < 3) {
            int stage = level.getBlockState(snap).getValue(SnapBloomBlock.STAGE);
            click(level, player, snap, new ItemStack(Items.BEEF));
            if (level.getBlockState(snap).getValue(SnapBloomBlock.STAGE) != stage + 1) {
                check(false, "snap bloom does not eat");
                break;
            }
        }
        player.getInventory().clearContent();
        player.setGameMode(net.minecraft.world.level.GameType.CREATIVE);
    }

    // ---------------------------------------------------------------- new chunks

    /** Finds the biome of a habitat, lets the game make 7 by 7 chunks there and counts the plants. */
    private static void wild(WildFlora.Habitat habitat) {
        ServerLevel level = server.getLevel(habitat == WildFlora.Habitat.NETHER_FOREST ? Level.NETHER : habitat == WildFlora.Habitat.END ? Level.END : Level.OVERWORLD);
        var tag = ChlorisTags.habitat(habitat);
        var found = level.findClosestBiome3d(biome -> biome.is(tag), new BlockPos(habitat == WildFlora.Habitat.END ? 1500 : 0, 64, 0), 6400, 32, 64);
        if (found == null) {
            Chloris.LOG.info("[probe] {}: no such biome near", habitat);
            return;
        }
        BlockPos middle = found.getFirst();
        Map<String, Integer> count = new TreeMap<>();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        int floating = 0;
        for (int cx = -3; cx <= 3; cx++) {
            for (int cz = -3; cz <= 3; cz++) {
                var chunk = level.getChunk((middle.getX() >> 4) + cx, (middle.getZ() >> 4) + cz);
                for (int x = 0; x < 16; x++) {
                    for (int z = 0; z < 16; z++) {
                        int top = chunk.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE, x, z) + 1;
                        for (int y = level.dimensionType().minY(); y <= top; y++) {
                            BlockState state = chunk.getBlockState(pos.set(chunk.getPos().getMinBlockX() + x, y, chunk.getPos().getMinBlockZ() + z));
                            if (state.isAir()) {
                                continue;
                            }
                            String name = BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString();
                            if (name.startsWith("chloris:")) {
                                count.merge(name.substring(8), 1, Integer::sum);
                                if (Math.abs(cx) < 3 && Math.abs(cz) < 3 && !state.canSurvive(level, pos)) {
                                    floating++;
                                    Chloris.LOG.info("[probe] floats: {} at {} on {}", state, pos.toShortString(), level.getBlockState(pos.below()));
                                }
                            }
                        }
                    }
                }
            }
        }
        Chloris.LOG.info("[probe] {} at {} in {}: {}", habitat, middle.toShortString(), found.getSecond().unwrapKey().map(Object::toString).orElse("?"), count);
        // The next chunk may still turn grass into sand after the plants stand there, the flowers of the game know that too
        int all = count.values().stream().mapToInt(Integer::intValue).sum();
        check(all > 0 && floating * 50 <= all, floating + " of " + all + " plants of " + habitat + " float");
    }
}
