/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * The part of the probe for insects, pollination, jars, earthworms and worm soil.
 * In: a running server from Probe, a player if there is one. Out: checks in the log.
 * INVARIANT: stays within the four forced chunks at 0 to 31, high above the ground.
 */
package woldan.chloris;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ComposterBlock;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import woldan.chloris.block.FlytrapBlock;
import woldan.chloris.block.InsectJarBlock;
import woldan.chloris.core.*;
import woldan.chloris.entity.*;
import woldan.chloris.platform.WormStore;
import woldan.chloris.registry.*;
import woldan.chloris.world.PollinationWork;
import woldan.chloris.world.WormSoil;

final class LifeProbe {
    private static final int Y = 220;
    private static final AABB PLACE = new AABB(0, Y - 12, 0, 32, Y + 24, 32);

    private LifeProbe() {
    }

    private static void clean(ServerLevel level) {
        for (BlockPos pos : BlockPos.betweenClosed(0, Y - 2, 0, 31, Y + 9, 31)) {
            if (!level.getBlockState(pos).isAir()) {
                level.setBlock(pos, Blocks.AIR.defaultBlockState(), 2);
            }
        }
        level.getEntitiesOfClass(Entity.class, PLACE).stream().filter(e -> !(e instanceof ServerPlayer)).forEach(Entity::discard);
    }

    private static void floor(ServerLevel level, Block block) {
        for (int x = 0; x < 32; x++) {
            for (int z = 0; z < 32; z++) {
                level.setBlock(new BlockPos(x, Y - 1, z), block.defaultBlockState(), 2);
            }
        }
    }

    private static void flower(ServerLevel level, BlockPos pos, Flora flora) {
        Probe.put(level, pos, ChlorisBlocks.of(flora).defaultBlockState(), flora);
    }

    private static int items(ServerLevel level, Item item) {
        return level.getEntitiesOfClass(ItemEntity.class, PLACE, e -> e.getItem().is(item)).stream().mapToInt(e -> e.getItem().getCount()).sum();
    }

    private static InsectEntity insect(ServerLevel level, Insect kind, Vec3 at) {
        InsectEntity insect = ChlorisEntities.make(ChlorisEntities.of(kind.order), level);
        insect.variant(kind.variant());
        insect.setPersistenceRequired();
        insect.setPos(at.x, at.y, at.z);
        level.addFreshEntity(insect);
        return insect;
    }

    static void run(MinecraftServer server, ServerLevel level) throws InterruptedException {
        Probe.on(() -> {
            level.setDayTime(6000);
            level.setWeatherParameters(100000, 0, false, false);
            clean(level);
            growth(level);
            water(level);
            finds(level);
            clean(level);
            jar(level);
            clean(level);
            breeding(level);
            clean(level);
            bee(level);
            clean(level);
        });
        thrown(level);
        mark(level);
        disk(server, level);
        Probe.on(() -> clean(level));
        hunt(level);
        if (!server.getPlayerList().getPlayers().isEmpty()) {
            player(level, server.getPlayerList().getPlayers().get(0));
        }
        Probe.on(() -> clean(level));
    }

    // ---------------------------------------------------------------- worms

    private static void growth(ServerLevel level) {
        floor(level, Blocks.DIRT);
        BlockPos soil = new BlockPos(4, Y - 1, 4);
        Probe.check(!WormSoil.fertile(level, soil) && WormSoil.accepts(level, soil), "dirt takes no worm");
        for (int i = 0; i < 3; i++) {
            Probe.check(WormSoil.feed(level, soil), "worm " + i + " is refused");
        }
        Probe.check(!WormSoil.feed(level, soil) && WormSoil.left(level, soil) == 72000, "no cap, " + WormSoil.left(level, soil));
        level.setBlock(soil.south(3), Blocks.STONE.defaultBlockState(), 2);
        Probe.check(!WormSoil.feed(level, soil.south(3)), "stone takes a worm");
        BlockPos farm = soil.east(4);
        level.setBlock(farm, Blocks.FARMLAND.defaultBlockState().setValue(FarmBlock.MOISTURE, 7), 2);
        level.setBlock(farm.above(), Blocks.WHEAT.defaultBlockState(), 2);
        grow(level, farm, 400);
        Probe.check(level.getBlockState(farm.above()).getValue(CropBlock.AGE) > 2, "wheat does not grow");
        BlockPos cane = soil.east(8);
        level.setBlock(cane.north(), Blocks.WATER.defaultBlockState(), 2);
        level.setBlock(cane.above(), Blocks.SUGAR_CANE.defaultBlockState(), 2);
        grow(level, cane, 80);
        Probe.check(level.getBlockState(cane.above(3)).is(Blocks.SUGAR_CANE), "sugar cane does not grow");
        BlockPos tree = soil.east(12);
        level.setBlock(tree.above(), Blocks.OAK_SAPLING.defaultBlockState(), 2);
        grow(level, tree, 400);
        Probe.check(level.getBlockState(tree.above()).is(Blocks.OAK_LOG), "sapling does not grow");
        BlockPos pod = soil.east(16);
        for (int i = 1; i < 5; i++) {
            level.setBlock(pod.above(i), Blocks.JUNGLE_LOG.defaultBlockState(), 2);
        }
        level.setBlock(pod.above(2).south(), Blocks.COCOA.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.NORTH), 2);
        grow(level, pod, 800);
        Probe.check(level.getBlockState(pod.above(2).south()).getValue(BlockStateProperties.AGE_2) > 0, "cocoa does not grow");
        BlockPos bamboo = soil.south(8);
        level.setBlock(bamboo.above(), Blocks.BAMBOO.defaultBlockState(), 2);
        grow(level, bamboo, 60);
        Probe.check(level.getBlockState(bamboo.above(3)).is(Blocks.BAMBOO), "bamboo does not grow");
        BlockPos melon = soil.south(8).east(4);
        level.setBlock(melon, Blocks.FARMLAND.defaultBlockState().setValue(FarmBlock.MOISTURE, 7), 2);
        level.setBlock(melon.above(), Blocks.MELON_STEM.defaultBlockState(), 2);
        grow(level, melon, 400);
        Probe.check(!level.getBlockState(melon.above()).is(Blocks.MELON_STEM) || level.getBlockState(melon.above()).getValue(BlockStateProperties.AGE_7) > 2, "melon does not grow");
        BlockPos lavender = soil.south(8).east(8);
        flower(level, lavender.above(), Flora.LAVENDER);
        grow(level, lavender, 200);
        Probe.check(level.getBlockState(lavender.above()).getValue(BlockStateProperties.AGE_1) == 1, "lavender does not grow");
        BlockPos copper = soil.south(8).east(12);
        level.setBlock(copper.above(), Blocks.COPPER_BLOCK.defaultBlockState(), 2);
        grow(level, copper, 3000);
        Probe.check(level.getBlockState(copper.above()).is(Blocks.COPPER_BLOCK), "worms make copper rust");
        WormSoil.forget(level, soil);
    }

    private static void grow(ServerLevel level, BlockPos soil, int count) {
        for (int i = 0; i < count; i++) {
            WormSoil.grow(level, soil, level.getRandom());
        }
    }

    /** How many of 40 dry fields are still wet after some random ticks. */
    private static int wet(ServerLevel level, boolean worms) {
        int wet = 0;
        BlockPos pos = new BlockPos(2, Y + 4, 28);
        for (int i = 0; i < 40; i++) {
            level.setBlock(pos, Blocks.FARMLAND.defaultBlockState().setValue(FarmBlock.MOISTURE, 7), 2);
            if (worms) {
                WormSoil.feed(level, pos);
            }
            for (int k = 0; k < 8; k++) {
                level.getBlockState(pos).randomTick(level, pos, level.getRandom());
            }
            BlockState state = level.getBlockState(pos);
            wet += state.is(Blocks.FARMLAND) && state.getValue(FarmBlock.MOISTURE) > 0 ? 1 : 0;
            WormSoil.forget(level, pos);
        }
        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 2);
        return wet;
    }

    private static void water(ServerLevel level) {
        int common = wet(level, false);
        int worms = wet(level, true);
        Probe.check(common == 0 && worms > 35, "wet fields: " + common + " common, " + worms + " with worms");
    }

    /** The hoe and the composter, both without a player. */
    private static void finds(ServerLevel level) {
        BlockPos pos = new BlockPos(20, Y - 1, 20);
        for (int i = 0; i < 300; i++) {
            level.setBlock(pos, Blocks.DIRT.defaultBlockState(), 2);
            Items.IRON_HOE.useOn(new UseOnContext(level, null, InteractionHand.MAIN_HAND, new ItemStack(Items.IRON_HOE),
                    new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false)));
        }
        int found = items(level, ChlorisItems.EARTHWORM.get());
        Probe.check(found > 12 && found < 75, found + " worms in 300 tilled blocks");
        level.getEntitiesOfClass(ItemEntity.class, PLACE).forEach(Entity::discard);
        for (int i = 0; i < 10; i++) {
            level.setBlock(pos, Blocks.COMPOSTER.defaultBlockState().setValue(ComposterBlock.LEVEL, 8), 2);
            ComposterBlock.extractProduce(null, level.getBlockState(pos), level, pos);
        }
        found = items(level, ChlorisItems.EARTHWORM.get());
        Probe.check(found >= 10 && found <= 20, found + " worms in 10 composters");
    }

    private static void thrown(ServerLevel level) throws InterruptedException {
        BlockPos field = new BlockPos(6, Y - 1, 6);
        BlockPos stone = new BlockPos(16, Y - 1, 6);
        BlockPos crop = new BlockPos(6, Y - 1, 16);
        Probe.on(() -> {
            floor(level, Blocks.STONE);
            level.setBlock(field, Blocks.GRASS_BLOCK.defaultBlockState(), 2);
            level.setBlock(stone, Blocks.STONE.defaultBlockState(), 2);
            level.setBlock(crop, Blocks.FARMLAND.defaultBlockState(), 2);
            level.setBlock(crop.above(), Blocks.WHEAT.defaultBlockState(), 2);
            for (BlockPos pos : List.of(field, stone, crop)) {
                ThrownEarthworm worm = new ThrownEarthworm(ChlorisEntities.THROWN_EARTHWORM.get(), level);
                worm.setItem(new ItemStack(ChlorisItems.EARTHWORM.get()));
                worm.setPos(pos.getX() + 0.5, pos.getY() + 4, pos.getZ() + 0.5);
                level.addFreshEntity(worm);
            }
        });
        Probe.within("a thrown worm does not dig itself in", () -> WormSoil.fertile(level, field));
        Probe.within("a worm thrown at a crop is lost", () -> WormSoil.fertile(level, crop));
        Probe.within("a worm on stone is lost", () -> items(level, ChlorisItems.EARTHWORM.get()) == 1);
        Probe.within("worms stay on the ground", () -> level.getEntitiesOfClass(EarthwormEntity.class, PLACE).isEmpty());
    }

    private static void mark(ServerLevel level) throws InterruptedException {
        BlockPos field = new BlockPos(6, Y - 1, 6);
        Probe.within("no mark for the screen", () -> marks(level).stream().mapToInt(m -> SoilCode.count(m.soils())).sum() == 2);
        Probe.on(() -> {
            for (SoilMark mark : marks(level)) {
                int x = (mark.blockPosition().getX() & ~15) + SoilCode.x(mark.soils(), 0);
                int z = (mark.blockPosition().getZ() & ~15) + SoilCode.z(mark.soils(), 0);
                Probe.check(x == 6 && (z == 6 || z == 16) && SoilCode.y(mark.soils(), 0) == Y - 1, "the mark is somewhere else, " + x + " " + z);
                mark.discard();
            }
        });
        Probe.within("a lost mark does not come back", () -> marks(level).size() == 2);
        Probe.on(() -> level.setBlock(field, Blocks.STONE.defaultBlockState(), 2));
        Probe.within("stone keeps its worms", () -> !WormSoil.fertile(level, field));
        Probe.on(() -> level.setBlock(field, Blocks.GRASS_BLOCK.defaultBlockState(), 2));
    }

    private static List<SoilMark> marks(ServerLevel level) {
        return new ArrayList<>(level.getEntitiesOfClass(SoilMark.class, PLACE));
    }

    /** Saves, makes the game forget what it has read and reads again. */
    private static void disk(MinecraftServer server, ServerLevel level) throws InterruptedException {
        BlockPos crop = new BlockPos(6, Y - 1, 16);
        WormStore[] first = {null};
        long[] end = {0};
        Probe.on(() -> {
            first[0] = WormStore.of(level);
            end[0] = WormSoil.left(level, crop) + level.getGameTime();
            server.saveEverything(false, true, true);
        });
        var root = server.getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT);
        Probe.within("no chloris_worms.dat", () -> {
            try (var files = Files.walk(root)) {
                return files.anyMatch(f -> f.getFileName().toString().equals("chloris_worms.dat"));
            } catch (java.io.IOException | java.io.UncheckedIOException e) {
                return false;
            }
        });
        Probe.on(() -> {
            try {
                for (Field field : level.getDataStorage().getClass().getDeclaredFields()) {
                    if (Map.class.isAssignableFrom(field.getType())) {
                        field.setAccessible(true);
                        ((Map<?, ?>) field.get(level.getDataStorage())).clear();
                    }
                }
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException(e);
            }
            WormStore again = WormStore.of(level);
            Probe.check(again != first[0] && WormSoil.left(level, crop) + level.getGameTime() == end[0], "worm soil is not read back from disk");
            first[0].marks.values().forEach(Entity::discard);
        });
    }

    // ---------------------------------------------------------------- flowers and insects

    private static void jar(ServerLevel level) {
        BlockPos pos = new BlockPos(5, Y, 5);
        for (int i = 0; i <= Insect.values().length; i++) {
            BlockState state = ChlorisBlocks.INSECT_JAR.get().defaultBlockState().setValue(InsectJarBlock.INSECT, i);
            level.setBlock(pos, state, 2);
            List<ItemStack> drops = Block.getDrops(state, level, pos, null);
            boolean right = drops.stream().anyMatch(s -> s.is(ChlorisBlocks.INSECT_JAR.get().asItem())) && drops.size() == (i == 0 ? 1 : 2);
            if (i > 0) {
                Item insect = ChlorisItems.insect(Insect.values()[i - 1]);
                right &= drops.stream().anyMatch(s -> s.is(insect)) && new ItemStack(insect).is(ChlorisTags.TRAP_FOOD) && state.getLightEmission() > 0;
            }
            Probe.check(right, "jar " + i + " drops " + drops);
        }
        Probe.check(new ItemStack(ChlorisItems.EARTHWORM.get()).is(ChlorisTags.SNAP_BLOOM_FOOD), "snap bloom does not like worms");
        for (Insect.Order order : Insect.Order.values()) {
            Probe.check(ChlorisEntities.of(order).is(ChlorisTags.INSECTS), order + " is no insect");
        }
    }

    private static void breeding(ServerLevel level) {
        Flora[][] pairs = {{Flora.BLACK_ROSE, Flora.BLUEBELL, Flora.ROYAL_INDIGO_ROSE}, {Flora.GHOST_ORCHID, Flora.SUN_MARIGOLD, Flora.SOLARIS_ORCHID},
                {Flora.BLUE_HYDRANGEA, Flora.PINK_HYDRANGEA, Flora.PRISM_HYDRANGEA}, {Flora.GOLDEN_LOTUS, Flora.PINK_WATER_LILY, Flora.GILDED_LOTUS}};
        BlockPos pos = new BlockPos(10, Y, 10);
        for (Flora[] pair : pairs) {
            floor(level, pair[0].soil == Flora.Soil.WATER ? Blocks.WATER : Blocks.DIRT);
            int children = 0;
            for (int i = 0; i < 500; i++) {
                for (BlockPos near : BlockPos.betweenClosed(pos.offset(-3, 0, -3), pos.offset(3, 1, 3))) {
                    level.setBlock(near, Blocks.AIR.defaultBlockState(), 2);
                }
                level.setBlock(pos, ChlorisBlocks.of(pair[0]).defaultBlockState(), 2);
                level.setBlock(pos.east(), ChlorisBlocks.of(pair[1]).defaultBlockState(), 2);
                PollinationWork.visit(level, pos, level.getRandom());
                children += count(level, pos, pair[2]);
            }
            Probe.check(children > 6 && children < 60, children + " times " + pair[2].path + " in 500 visits");
        }
        floor(level, Blocks.DIRT);
        for (BlockPos near : BlockPos.betweenClosed(pos.offset(-3, 0, -3), pos.offset(3, 1, 3))) {
            level.setBlock(near, Blocks.AIR.defaultBlockState(), 2);
        }
        level.setBlock(pos, ChlorisBlocks.of(Flora.MARIGOLD).defaultBlockState(), 2);
        for (int i = 0; i < 3000; i++) {
            PollinationWork.visit(level, pos, level.getRandom());
        }
        int meadow = count(level, pos, Flora.MARIGOLD);
        Probe.check(meadow > 2 && meadow <= Pollination.CROWD, meadow + " marigolds after 3000 visits");
    }

    private static int count(ServerLevel level, BlockPos middle, Flora flora) {
        int count = 0;
        for (BlockPos pos : BlockPos.betweenClosed(middle.offset(-5, -1, -5), middle.offset(5, 2, 5))) {
            count += level.getBlockState(pos).is(ChlorisBlocks.of(flora)) ? 1 : 0;
        }
        return count;
    }

    /** Fills a bee with nectar the way its own goal does. The names of the hidden parts differ between loaders, their types do not. */
    private static void bee(ServerLevel level) {
        floor(level, Blocks.DIRT);
        BlockPos pos = new BlockPos(10, Y, 10);
        Entity bee = EntityType.BEE.create(level
                //? if >=1.21.2
                , net.minecraft.world.entity.EntitySpawnReason.COMMAND
                //? end
        );
        bee.setPos(Vec3.atCenterOf(pos.above()));
        bee.tickCount = 5;
        int children = 0;
        try {
            for (Field field : bee.getClass().getDeclaredFields()) {
                if (field.getType() == BlockPos.class) {
                    field.setAccessible(true);
                    field.set(bee, pos);
                }
            }
            List<Method> flags = new ArrayList<>();
            for (Method method : bee.getClass().getDeclaredMethods()) {
                if (method.getReturnType() == void.class && method.getParameterCount() == 1 && method.getParameterTypes()[0] == boolean.class) {
                    method.setAccessible(true);
                    flags.add(method);
                }
            }
            for (int i = 0; i < 400; i++) {
                for (BlockPos near : BlockPos.betweenClosed(pos.offset(-3, 0, -3), pos.offset(3, 1, 3))) {
                    level.setBlock(near, Blocks.AIR.defaultBlockState(), 2);
                }
                level.setBlock(pos, ChlorisBlocks.of(Flora.BLACK_ROSE).defaultBlockState(), 2);
                level.setBlock(pos.east(), ChlorisBlocks.of(Flora.BLUEBELL).defaultBlockState(), 2);
                for (Method flag : flags) {
                    flag.invoke(bee, true);
                }
                children += count(level, pos, Flora.ROYAL_INDIGO_ROSE);
            }
        } catch (ReflectiveOperationException e) {
            Probe.check(false, "bee cannot be asked, " + e);
        }
        Probe.check(children > 4, "bees breed " + children + " roses");
    }

    private static void hunt(ServerLevel level) throws InterruptedException {
        BlockPos trap = new BlockPos(6, Y, 6);
        BlockPos sundew = new BlockPos(26, Y, 6);
        BlockPos meadow = new BlockPos(14, Y, 24);
        List<InsectEntity> all = new ArrayList<>();
        Probe.on(() -> {
            floor(level, Blocks.GRASS_BLOCK);
            level.setDayTime(6000);
            flower(level, trap, Flora.VENUS_FLYTRAP);
            flower(level, sundew, Flora.GIANT_SNAP_BLOOM);
            for (int i = 0; i < 4; i++) {
                insect(level, Insect.FLY, Vec3.atCenterOf(trap.offset(4, 1, i)));
                insect(level, Insect.FLY, Vec3.atCenterOf(sundew.offset(-4, 1, i)));
            }
            for (int i = 0; i < 6; i++) {
                level.setBlock(meadow.offset(i % 3 * 2, 0, i / 3 * 2), ChlorisBlocks.of(Flora.MARIGOLD).defaultBlockState(), 2);
            }
            for (Insect insect : Insect.values()) {
                if (insect.order == Insect.Order.BUTTERFLY) {
                    all.add(insect(level, insect, Vec3.atCenterOf(meadow.offset(insect.variant() - 4, 2, -3))));
                }
            }
        });
        for (InsectEntity insect : all) {
            Probe.check(insect.insect().order == Insect.Order.BUTTERFLY, "wrong variant");
        }
        Probe.within("no butterfly lands on a flower", 40, () -> all.stream().anyMatch(InsectEntity::resting));
        Probe.within("the flytrap catches no fly", 60, () -> level.getBlockState(trap).getValue(FlytrapBlock.PHASE) != TrapPhase.OPEN.ordinal());
        Probe.within("the snap bloom catches no fly", 60, () -> level.getBlockState(sundew).getValue(woldan.chloris.block.SnapBloomBlock.STAGE) > 0);
        Probe.on(() -> {
            long near = all.stream().filter(i -> i.isAlive() && i.distanceToSqr(Vec3.atCenterOf(meadow)) < 24 * 24).count();
            // One or two may have ended in the flytrap
            Probe.check(near >= all.size() - 2, "only " + near + " of " + all.size() + " butterflies stay around");
        });
    }

    // ---------------------------------------------------------------- a real player

    private static int has(ServerPlayer player, Item item) {
        return player.getInventory().countItem(item);
    }

    private static void player(ServerLevel level, ServerPlayer player) throws InterruptedException {
        BlockPos stand = new BlockPos(16, Y, 16);
        BlockPos jar = stand.south(2);
        BlockPos field = stand.east(3);
        InsectEntity[] target = {null};
        Probe.on(() -> {
            clean(level);
            floor(level, Blocks.GRASS_BLOCK);
            player.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
            player.getInventory().clearContent();
            player.teleportTo(stand.getX() + 0.5, Y, stand.getZ() + 0.5);
        });
        Thread.sleep(1500);
        Probe.on(() -> {
            player.setXRot(0);
            player.setYRot(0);
            target[0] = insect(level, Insect.BLUE_MORPHO, player.getEyePosition().add(player.getViewVector(1.0F).scale(2.5)));
            ItemStack net = new ItemStack(ChlorisItems.BUG_NET.get());
            player.setItemInHand(InteractionHand.MAIN_HAND, net);
            player.gameMode.useItem(player, level, net, InteractionHand.MAIN_HAND);
            Item morpho = ChlorisItems.insect(Insect.BLUE_MORPHO);
            Probe.check(has(player, morpho) == 1 && target[0].isRemoved() && net.getDamageValue() == 1, "the net catches nothing");
            level.setBlock(jar, ChlorisBlocks.INSECT_JAR.get().defaultBlockState(), 2);
            player.getInventory().clearContent();
            Probe.click(level, player, jar, new ItemStack(morpho));
            Probe.check(level.getBlockState(jar).getValue(InsectJarBlock.INSECT) == Insect.BLUE_MORPHO.ordinal() + 1 && player.getInventory().isEmpty(), "the jar stays empty");
            Probe.click(level, player, jar, ItemStack.EMPTY);
            Probe.check(level.getBlockState(jar).getValue(InsectJarBlock.INSECT) == 0 && has(player, morpho) == 1, "the jar gives nothing back");
            Probe.click(level, player, field.below(), new ItemStack(ChlorisItems.insect(Insect.LUNA_MOTH)));
            Probe.check(level.getEntitiesOfClass(MothEntity.class, PLACE, m -> m.insect() == Insect.LUNA_MOTH && m.isPersistenceRequired()).size() == 1, "no moth is let go");
            harvest(level, player, field);
            player.getInventory().clearContent();
            // Thrown at the ground ahead, and dropped with Q
            player.setXRot(60);
            ItemStack worms = new ItemStack(ChlorisItems.EARTHWORM.get(), 2);
            player.setItemInHand(InteractionHand.MAIN_HAND, worms);
            player.gameMode.useItem(player, level, worms, InteractionHand.MAIN_HAND);
            Probe.check(worms.getCount() == 1 && level.getEntitiesOfClass(ThrownEarthworm.class, PLACE).size() == 1, "no worm is thrown");
        });
        int[] before = {0};
        Probe.within("the thrown worm of a player is lost", () -> (before[0] = WormStore.of(level).ledger.size()) >= 1);
        Probe.on(() -> {
            player.setYRot(180);
            player.setXRot(20);
            player.drop(new ItemStack(ChlorisItems.EARTHWORM.get()), true);
        });
        Probe.within("a dropped worm stays on the ground", 15, () -> WormStore.of(level).ledger.size() == before[0] + 1
                && items(level, ChlorisItems.EARTHWORM.get()) == 0);
        Probe.on(() -> {
            level.setWeatherParameters(0, 100000, true, false);
            player.getInventory().clearContent();
        });
        Probe.within("no worm comes out in the rain", 60, () -> !level.getEntitiesOfClass(EarthwormEntity.class, PLACE).isEmpty());
        Probe.on(() -> {
            EarthwormEntity worm = level.getEntitiesOfClass(EarthwormEntity.class, PLACE).get(0);
            player.interactOn(worm, InteractionHand.MAIN_HAND);
            Probe.check(has(player, ChlorisItems.EARTHWORM.get()) == 1 && worm.isRemoved(), "the worm cannot be picked up");
            level.setWeatherParameters(100000, 0, false, false);
            level.setDayTime(6000);
            // A dense garden: with a few flowers a whole minute without a butterfly is plain bad luck in one of four runs
            for (BlockPos pos : BlockPos.betweenClosed(stand.offset(-15, 0, -15), stand.offset(14, 0, 14))) {
                if ((pos.getX() + pos.getZ()) % 2 == 0 && pos.distManhattan(stand) > 4 && level.getBlockState(pos).isAir()) {
                    level.setBlock(pos, ChlorisBlocks.of(Flora.CAMELLIA).defaultBlockState(), 2);
                }
            }
            level.getEntitiesOfClass(InsectEntity.class, PLACE.inflate(150)).forEach(Entity::discard);
        });
        Probe.within("no butterfly comes by itself", 60, () -> !level.getEntitiesOfClass(ButterflyEntity.class, PLACE).isEmpty());
        Probe.on(() -> {
            level.setDayTime(18000);
            level.setBlock(stand.west(2), Blocks.LANTERN.defaultBlockState(), 2);
        });
        Probe.within("no moth comes at night", 60, () -> !level.getEntitiesOfClass(MothEntity.class, PLACE).isEmpty());
        Probe.on(() -> {
            int count = level.getEntitiesOfClass(InsectEntity.class, player.getBoundingBox().inflate(32)).size();
            Probe.check(count <= ChlorisConfig.Insects.PER_PLAYER.asInt(), count + " insects around one player");
            level.setDayTime(6000);
            player.getInventory().clearContent();
            player.setGameMode(net.minecraft.world.level.GameType.CREATIVE);
        });
    }

    /** 400 ripe fields with worms and 400 without. */
    private static void harvest(ServerLevel level, ServerPlayer player, BlockPos field) {
        int[] wheat = new int[2];
        int[] truffles = new int[2];
        for (int worms = 0; worms < 2; worms++) {
            level.getEntitiesOfClass(ItemEntity.class, PLACE).forEach(Entity::discard);
            for (int i = 0; i < 400; i++) {
                level.setBlock(field.below(), Blocks.FARMLAND.defaultBlockState().setValue(FarmBlock.MOISTURE, 7), 2);
                level.setBlock(field, Blocks.WHEAT.defaultBlockState().setValue(CropBlock.AGE, 7), 2);
                if (worms == 1) {
                    WormSoil.feed(level, field.below());
                }
                player.gameMode.destroyBlock(field);
            }
            wheat[worms] = items(level, Items.WHEAT) + items(level, Items.WHEAT_SEEDS);
            truffles[worms] = items(level, ChlorisItems.GARDEN_TRUFFLE.get());
        }
        Probe.check(wheat[1] > wheat[0] && truffles[0] == 0 && truffles[1] < 20, "harvest " + wheat[0] + " and " + wheat[1] + ", truffles " + truffles[0] + " and " + truffles[1]);
        level.getEntitiesOfClass(ItemEntity.class, PLACE).forEach(Entity::discard);
        for (int i = 0; i < 200; i++) {
            level.setBlock(field.below(), Blocks.MUD.defaultBlockState(), 2);
            player.gameMode.destroyBlock(field.below());
        }
        int found = items(level, ChlorisItems.EARTHWORM.get());
        Probe.check(found > 6 && found < 55, found + " worms in 200 blocks of mud");
        level.getEntitiesOfClass(ItemEntity.class, PLACE).forEach(Entity::discard);
        level.setBlock(field.below(), Blocks.GRASS_BLOCK.defaultBlockState(), 2);
        WormSoil.forget(level, field.below());
    }
}
