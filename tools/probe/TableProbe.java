/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * Lays tables, bakes, brews and eats together in a running server.
 * In: a server and two guests, players or stand-ins of the loader. Out: checks for tools/probe/Probe.
 * INVARIANT: clicks go through the same method as those of a real player.
 */
package woldan.chloris;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.AABB;
import woldan.chloris.block.CezveBlock;
import woldan.chloris.block.SamovarBlock;
import woldan.chloris.core.Comfort;
import woldan.chloris.core.Crop;
import woldan.chloris.core.Dish;
import woldan.chloris.core.KitchenRules;
import woldan.chloris.entity.LaidTable;
import woldan.chloris.platform.ChlorisVersionBridge;
import woldan.chloris.registry.ChlorisBlocks;
import woldan.chloris.registry.ChlorisCrops;
import woldan.chloris.registry.ChlorisEffects;
import woldan.chloris.registry.ChlorisFoods;

public final class TableProbe {
    private static final int Y = 250;

    private TableProbe() {
    }

    private static ServerPlayer guest(ServerLevel level, String name) {
        java.util.UUID id = java.util.UUID.nameUUIDFromBytes(name.getBytes(java.nio.charset.StandardCharsets.UTF_8));
        ServerPlayer guest = null;
        //? if neoforge
        //~ guest = net.neoforged.neoforge.common.util.FakePlayerFactory.get(level, new com.mojang.authlib.GameProfile(id, name));
        //? elif forge && >=1.20.3
        //~ // This Forge has no stand-ins any more. The connection leads nowhere and only collects what it is told
        //~ com.mojang.authlib.GameProfile profile = new com.mojang.authlib.GameProfile(id, name);
        //~ guest = new ServerPlayer(level.getServer(), level, profile, net.minecraft.server.level.ClientInformation.createDefault());
        //~ new net.minecraft.server.network.ServerGamePacketListenerImpl(level.getServer(), connection(),
        //~         guest, cookie(profile));
        //? elif forge
        //~ guest = net.minecraftforge.common.util.FakePlayerFactory.get(level, new com.mojang.authlib.GameProfile(id, name));
        //? end
        return guest;
    }

    //? if forge && >=1.21
    //~ private static net.minecraft.network.Connection connection() {
    //~     return new net.minecraft.network.Connection(net.minecraft.network.protocol.PacketFlow.SERVERBOUND);
    //~ }
    //~
    //~ private static net.minecraft.server.network.CommonListenerCookie cookie(com.mojang.authlib.GameProfile profile) {
    //~     return net.minecraft.server.network.CommonListenerCookie.createInitial(profile, false);
    //~ }
    //? elif forge && >=1.20.3
    //~ private static net.minecraft.network.Connection connection() {
    //~     return new net.minecraft.network.Connection(net.minecraft.network.protocol.PacketFlow.SERVERBOUND) {
    //~         @Override
    //~         public void setListener(net.minecraft.network.PacketListener listener) {
    //~             // Asks a channel that is not there
    //~         }
    //~     };
    //~ }
    //~
    //~ private static net.minecraft.server.network.CommonListenerCookie cookie(com.mojang.authlib.GameProfile profile) {
    //~     return net.minecraft.server.network.CommonListenerCookie.createInitial(profile);
    //~ }
    //? end

    private static int has(ServerPlayer player, Item item) {
        return player.getInventory().countItem(item);
    }

    private static void use(ServerLevel level, ServerPlayer player, BlockPos pos, Item item, int count) {
        Probe.click(level, player, pos, item == null ? ItemStack.EMPTY : new ItemStack(item, count));
    }

    static void run(ServerLevel level) throws InterruptedException {
        BlockPos table = new BlockPos(8, Y, 8);
        BlockPos oven = table.east(3);
        BlockPos samovar = table.south(3);
        BlockPos cezve = table.west(3);
        ServerPlayer[] two = new ServerPlayer[2];
        Probe.on(() -> {
            two[0] = guest(level, "Ayse");
            two[1] = guest(level, "Mehmet");
        });
        if (two[0] == null || two[1] == null) {
            return;
        }
        Item soup = ChlorisFoods.of(Dish.LENTIL_SOUP);
        Item simit = ChlorisFoods.of(Dish.SIMIT);
        Item tea = ChlorisFoods.of(Dish.TURKISH_TEA);
        Probe.on(() -> {
            for (ServerPlayer player : two) {
                player.setGameMode(GameType.SURVIVAL);
                player.setPos(table.getX() + 0.5, Y, table.getZ() + 2.0);
                player.getInventory().clearContent();
                player.getFoodData().setFoodLevel(4);
            }
            for (BlockPos pos : BlockPos.betweenClosed(table.offset(-5, -2, -5), table.offset(5, -1, 5))) {
                level.setBlock(pos, Blocks.STONE.defaultBlockState(), 2);
            }
            level.setBlock(table, ChlorisBlocks.SOFRA.get().defaultBlockState(), 3);
            level.setBlock(oven, ChlorisBlocks.STONE_OVEN.get().defaultBlockState(), 3);
            level.setBlock(samovar, ChlorisBlocks.SAMOVAR.get().defaultBlockState(), 3);
            level.setBlock(cezve.below(), Blocks.SAND.defaultBlockState(), 3);
            level.setBlock(cezve.below(2), Blocks.MAGMA_BLOCK.defaultBlockState(), 3);
            level.setBlock(cezve, ChlorisBlocks.CEZVE.get().defaultBlockState(), 3);

            // What is no food stays in the hand
            use(level, two[0], table, Items.STONE, 1);
            Probe.check(LaidTable.at(level, table) == null, "a stone lies on the table");
            level.setBlock(table.above(), Blocks.AIR.defaultBlockState(), 3);
            use(level, two[0], table, soup, 3);
            Probe.check(two[0].getMainHandItem().getCount() == 2, "the table takes " + (3 - two[0].getMainHandItem().getCount()) + " soups");
            use(level, two[1], table, simit, 1);
            use(level, two[1], table, Items.COOKED_BEEF, 1);
            use(level, two[1], table, Items.HONEY_BOTTLE, 1);
            Probe.check(LaidTable.at(level, table).free(0, 1, 2, 3) < 0, "four plates do not fill the table");
            use(level, two[1], table, Items.HONEY_BOTTLE, 1);
            Probe.check(has(two[1], Items.HONEY_BOTTLE) == 1, "a fifth plate is gone");
            for (ServerPlayer player : two) {
                player.getInventory().clearContent();
            }

            use(level, two[0], oven, ChlorisFoods.of(Dish.SIMIT), 1);
            Probe.check(LaidTable.at(level, oven) == null, "the oven takes what is baked");
            use(level, two[0], oven, BaseItems.raw("raw_simit"), 2);
            use(level, two[0], oven, Items.POTATO, 1);
            Probe.check(LaidTable.at(level, oven) != null && LaidTable.at(level, oven).free(0, 1, 2, 3) == 2, "raw food does not go into the oven");
            use(level, two[0], oven, Items.OAK_LOG, 2);
            Probe.check(level.getBlockState(oven).getValue(BlockStateProperties.LIT) && two[0].getMainHandItem().getCount() == 1, "a log does not light the oven");
            two[0].getInventory().clearContent();

            use(level, two[0], samovar, ChlorisCrops.fruit(Crop.TEA), 1);
            use(level, two[0], samovar, Items.WATER_BUCKET, 1);
            Probe.check(has(two[0], Items.BUCKET) == 1, "the bucket is gone");
            use(level, two[0], samovar, Items.CHARCOAL, 1);
            use(level, two[0], samovar, ChlorisCrops.fruit(Crop.TEA), 1);
            Probe.check(level.getBlockState(samovar).getValue(SamovarBlock.FILL) == KitchenRules.SAMOVAR_DRAWS, "the samovar is at " + level.getBlockState(samovar));

            Probe.check(CezveBlock.heated(level, cezve), "hot sand is cold");
            two[0].getInventory().clearContent();
            Probe.click(level, two[0], cezve, ChlorisVersionBridge.waterBottle());
            Probe.check(has(two[0], Items.GLASS_BOTTLE) == 1, "the bottle is gone");
            use(level, two[0], cezve, ChlorisFoods.ROASTED_COFFEE.get(), 1);
            Probe.check(level.getBlockState(cezve).getValue(CezveBlock.FILL) == KitchenRules.CEZVE_COFFEE, "the cezve is at " + level.getBlockState(cezve));
        });

        // Both hold their hand on the table until it is empty
        boolean[] done = new boolean[2];
        long[] begun = {0};
        Probe.on(() -> begun[0] = level.getGameTime());
        for (int i = 0; i < 400 && !done[0]; i++) {
            Thread.sleep(50);
            Probe.on(() -> {
                level.resetEmptyTime();
                LaidTable laid = LaidTable.at(level, table);
                done[0] = laid != null && laid.full(0, 1, 2, 3) < 0;
                for (int n = 0; n < 2 && !done[0]; n++) {
                    two[n].getInventory().setItem(8, ItemStack.EMPTY);
                    two[n].setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, ItemStack.EMPTY);
                    // Everybody begins at another plate
                    int seat = n == 0 ? laid.full(0, 1, 2, 3) : laid.full(3, 2, 1, 0);
                    two[n].getFoodData().setFoodLevel(4);
                    laid.bite(two[n], seat);
                }
            });
        }
        Probe.on(() -> {
            long took = level.getGameTime() - begun[0];
            Probe.check(done[0] && took >= 40, "the table is empty after " + took + " ticks: " + done[0]);
            Probe.check(has(two[0], Items.BOWL) + has(two[1], Items.BOWL) == 1, "the bowl of the soup is gone");
            Probe.check(has(two[0], Items.GLASS_BOTTLE) + has(two[1], Items.GLASS_BOTTLE) >= 1, "the bottle of the honey is gone");
            for (ServerPlayer player : two) {
                Probe.check(ChlorisVersionBridge.has(player, ChlorisEffects.of(Comfort.SHARED_TABLE)), "eating together gives nothing");
                Probe.check(player.getFoodData().getFoodLevel() > 4, "nobody is full");
                player.getInventory().clearContent();
            }
        });

        soon(level, "the oven does not bake", () -> {
            return LaidTable.at(level, oven) != null && LaidTable.baked(LaidTable.at(level, oven).plate(0)).isEmpty();
        });
        soon(level, "the tea does not draw", () -> {
            return KitchenRules.glasses(level.getBlockState(samovar).getValue(SamovarBlock.FILL)) == 6;
        });
        soon(level, "the coffee does not foam", () -> {
            return KitchenRules.cups(level.getBlockState(cezve).getValue(CezveBlock.FILL)) == 2;
        });
        Probe.on(() -> {
            use(level, two[0], oven, null, 0);
            use(level, two[0], oven, null, 0);
            Probe.check(has(two[0], simit) + has(two[0], Items.BAKED_POTATO) >= 1, "nothing comes out of the oven");
            two[0].getInventory().clearContent();
            int glasses = 0;
            for (int i = 0; i < 7; i++) {
                use(level, two[0], samovar, ChlorisFoods.TEA_GLASS.get(), 1);
                glasses += has(two[0], tea);
                two[0].getInventory().clearContent();
            }
            Probe.check(glasses == 6, "the samovar gives " + glasses + " glasses of tea instead of 6");
            Probe.check(level.getBlockState(samovar).getValue(SamovarBlock.FILL) == 0, "the samovar never gets empty, " + level.getBlockState(samovar));
            use(level, two[0], cezve, ChlorisFoods.TEA_CUP.get(), 1);
            Probe.check(has(two[0], ChlorisFoods.of(Dish.TURKISH_COFFEE)) == 1, "no coffee in the cup");

            // A table that is saved and read again keeps its plates, one that is broken drops them
            LaidTable laid = LaidTable.at(level, table);
            if (laid == null) {
                laid = LaidTable.lay(level, table, 6.0 / 16.0);
            }
            laid.serve(2, new ItemStack(soup));
            Probe.check(copy(level, laid).plate(2).is(soup) && copy(level, laid).plate(1).isEmpty(), "a saved table forgets its plates");
            level.setBlock(table, Blocks.AIR.defaultBlockState(), 3);
        });
        AABB place = new AABB(table).inflate(2.0);
        soon(level, "a broken table keeps its plates", () -> level.getEntitiesOfClass(ItemEntity.class, place, e -> e.getItem().is(soup)).size() == 1
                && LaidTable.at(level, table) == null);
        Probe.on(() -> {
            for (Block block : new Block[] {ChlorisBlocks.SOFRA.get(), ChlorisBlocks.STONE_OVEN.get(), ChlorisBlocks.SAMOVAR.get(), ChlorisBlocks.CEZVE.get()}) {
                level.setBlock(table, block.defaultBlockState(), 3);
                Probe.check(Probe.has(Probe.drops(level, table, Items.IRON_PICKAXE), block.asItem()), block + " drops nothing");
            }
            for (BlockPos pos : BlockPos.betweenClosed(table.offset(-5, -2, -5), table.offset(5, 1, 5))) {
                level.setBlock(pos, Blocks.AIR.defaultBlockState(), 2);
            }
            level.getEntitiesOfClass(ItemEntity.class, new AABB(table).inflate(6.0)).forEach(ItemEntity::discard);
        });
    }

    /** Waits up to 1000 ticks of the server, a slow computer must not look like a cold oven. */
    private static void soon(ServerLevel level, String what, java.util.function.BooleanSupplier test) throws InterruptedException {
        long[] time = {-1, 0};
        boolean[] done = {false};
        for (int i = 0; i < 900 && !done[0] && time[1] < 1000; i++) {
            Thread.sleep(100);
            Probe.on(() -> {
                level.resetEmptyTime();
                time[0] = time[0] < 0 ? level.getGameTime() : time[0];
                time[1] = level.getGameTime() - time[0];
                done[0] = test.getAsBoolean();
            });
        }
        Probe.check(done[0], what + " in " + time[1] + " ticks");
    }

    /** The same table after a restart. */
    private static LaidTable copy(ServerLevel level, LaidTable laid) {
        LaidTable other = new LaidTable(woldan.chloris.registry.ChlorisEntities.LAID_TABLE.get(), level);
        //? if >=1.21.6
        var out = net.minecraft.world.level.storage.TagValueOutput.createWithContext(net.minecraft.util.ProblemReporter.DISCARDING, level.registryAccess());
        laid.saveWithoutId(out);
        other.load(net.minecraft.world.level.storage.TagValueInput.create(net.minecraft.util.ProblemReporter.DISCARDING, level.registryAccess(), out.buildResult()));
        //? else
        //~ other.load(laid.saveWithoutId(new net.minecraft.nbt.CompoundTag()));
        //? end
        return other;
    }

    /** Items without a field of their own. */
    private static final class BaseItems {
        static Item raw(String path) {
            return ChlorisVersionBridge.registry(Registries.ITEM).stream().filter(item -> item.toString().endsWith(path)).findFirst().orElseThrow();
        }
    }
}
