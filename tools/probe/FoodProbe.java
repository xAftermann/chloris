/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * The part of the probe for crops, dishes and the effects of the kitchen.
 * In: a running server from Probe, a player if there is one. Out: checks in the log.
 * INVARIANT: stays within the four forced chunks at 0 to 31, high above the ground.
 */
package woldan.chloris;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ComposterBlock;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import woldan.chloris.core.*;
import woldan.chloris.platform.ChlorisVersionBridge;
import woldan.chloris.platform.CropBase;
import woldan.chloris.platform.DishItem;
import woldan.chloris.registry.*;
import woldan.chloris.world.Comforts;

public final class FoodProbe {
    private static final int Y = 240;
    private static final AABB PLACE = new AABB(0, Y - 8, 0, 32, Y + 12, 32);

    /** True while a meal runs. The client test holds its use key down then, or the game would put the food away. */
    public static volatile boolean eating;

    private FoodProbe() {
    }

    private static void clean(ServerLevel level) {
        for (BlockPos pos : BlockPos.betweenClosed(0, Y - 2, 0, 31, Y + 4, 31)) {
            if (!level.getBlockState(pos).isAir()) {
                level.setBlock(pos, Blocks.AIR.defaultBlockState(), 2);
            }
        }
        level.getEntitiesOfClass(ItemEntity.class, PLACE).forEach(ItemEntity::discard);
        level.getEntitiesOfClass(ArmorStand.class, PLACE).forEach(ArmorStand::discard);
    }

    private static int lying(ServerLevel level, Item item) {
        return level.getEntitiesOfClass(ItemEntity.class, PLACE, e -> e.getItem().is(item)).stream().mapToInt(e -> e.getItem().getCount()).sum();
    }

    private static BlockState soil(Crop crop) {
        return switch (crop.kind) {
            case WATER -> Blocks.MUD.defaultBlockState();
            case DESERT -> Blocks.SAND.defaultBlockState();
            default -> Blocks.FARMLAND.defaultBlockState().setValue(FarmBlock.MOISTURE, 7);
        };
    }

    static void run(MinecraftServer server, ServerLevel level) throws InterruptedException {
        Probe.on(() -> {
            level.setDayTime(6000);
            clean(level);
            for (Crop crop : Crop.values()) {
                crop(level, new BlockPos(8, Y, 8), crop);
            }
            dishes(level);
            comforts(level);
            clean(level);
        });
        BlockPos stand = new BlockPos(20, Y, 20);
        Probe.on(() -> {
            level.setBlock(stand, Blocks.BREWING_STAND.defaultBlockState(), 2);
            Container pot = (Container) level.getBlockEntity(stand);
            pot.setItem(0, ChlorisVersionBridge.waterBottle());
            pot.setItem(1, ChlorisVersionBridge.waterBottle());
            pot.setItem(3, new ItemStack(ChlorisBlocks.of(Flora.MOONBLOOM)));
            pot.setItem(4, new ItemStack(Items.BLAZE_POWDER));
            Probe.check(pot.canPlaceItem(3, new ItemStack(ChlorisBlocks.of(Flora.STARLIGHT_DEWDROP))) && !pot.canPlaceItem(3, new ItemStack(Items.DIRT)),
                    "the brewing stand takes the wrong things");
        });
        // Brewing takes 400 ticks. Counted in ticks of the server, a slow computer must not look like a missing recipe
        long[] begun = {0};
        Probe.on(() -> begun[0] = level.getGameTime());
        long[] now = {0};
        for (int i = 0; i < 900 && now[0] < 460; i++) {
            Thread.sleep(200);
            Probe.on(() -> {
                now[0] = level.getGameTime() - begun[0];
                // A world without players falls asleep after 300 ticks, and the brewing stand with it
                level.resetEmptyTime();
            });
        }
        Probe.within("nothing is brewed", 5, () -> {
            level.resetEmptyTime();
            Container pot = (Container) level.getBlockEntity(stand);
            return pot.getItem(0).is(ChlorisFoods.of(Dish.MOONBLOOM_NIGHT_ELIXIR)) && pot.getItem(1).is(ChlorisFoods.of(Dish.MOONBLOOM_NIGHT_ELIXIR))
                    && pot.getItem(3).isEmpty();
        });
        if (!server.getPlayerList().getPlayers().isEmpty()) {
            player(level, server.getPlayerList().getPlayers().get(0));
        }
        Probe.on(() -> clean(level));
    }

    private static void crop(ServerLevel level, BlockPos pos, Crop crop) {
        Block block = ChlorisCrops.block(crop);
        Item fruit = ChlorisCrops.fruit(crop);
        Item seed = ChlorisCrops.seed(crop);
        BlockState young = block.defaultBlockState();
        level.setBlock(pos.below(), soil(crop), 2);
        level.setBlock(pos, young, 2);
        Probe.check(young.canSurvive(level, pos) && young.getValue(CropBase.STEP) == 0, crop + " cannot stand");
        Probe.check(young.is(BlockTags.CROPS) && young.is(BlockTags.BEE_GROWABLES), crop + " is in no tag");
        Probe.check(young.getFluidState().isEmpty() == (crop.kind != Crop.Kind.WATER), crop + " has the wrong water");
        List<ItemStack> drops = Probe.drops(level, pos, Items.AIR);
        Probe.check(drops.size() == 1 && drops.get(0).is(seed) && drops.get(0).getCount() == 1, crop + " young drops " + drops);
        Probe.check(((CropBase) block).isBonemealSuccess(level, level.getRandom(), pos, young), crop + " takes no bone meal");
        ((CropBase) block).performBonemeal(level, level.getRandom(), pos, young);
        Probe.check(level.getBlockState(pos).getValue(CropBase.STEP) == 1, crop + " bone meal gives " + level.getBlockState(pos));
        Probe.ticks(level, pos, 300);
        BlockState ripe = level.getBlockState(pos);
        Probe.check(ripe.is(block) && ripe.getValue(CropBase.STEP) == Crop.OLDEST, crop + " does not grow, " + ripe);
        Probe.check(ripe.getFluidState().isEmpty() == (crop.kind != Crop.Kind.WATER), crop + " loses its water");
        drops = Probe.drops(level, pos, Items.AIR);
        int fruits = drops.stream().filter(s -> s.is(fruit)).mapToInt(ItemStack::getCount).sum();
        Probe.check(fruits >= 2 && Probe.has(drops, seed), crop + " ripe drops " + drops);
        level.setBlock(pos.below(), Blocks.STONE.defaultBlockState(), 2);
        Probe.check(!ripe.canSurvive(level, pos), crop + " stands on stone");
        Probe.check(rots(level, pos, fruit) && rots(level, pos, seed), crop + " is no compost");
        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 2);
    }

    /** The first thing always lies down in an empty composter. NeoForge keeps its own list, so the block itself is asked. */
    private static boolean rots(ServerLevel level, BlockPos pos, Item item) {
        BlockState empty = Blocks.COMPOSTER.defaultBlockState();
        level.setBlock(pos, empty, 2);
        return ComposterBlock.insertItem(null, empty, level, new ItemStack(item), pos).getValue(ComposterBlock.LEVEL) == 1;
    }

    private static ArmorStand guest(ServerLevel level) {
        ArmorStand guest = new ArmorStand(level, 16.5, Y + 1, 16.5);
        guest.setNoGravity(true);
        level.addFreshEntity(guest);
        return guest;
    }

    private static void dishes(ServerLevel level) {
        ArmorStand guest = guest(level);
        for (Dish dish : Dish.values()) {
            ItemStack stack = new ItemStack(ChlorisFoods.of(dish), 2);
            String kind = stack.getUseAnimation().name();
            //? if >=1.20.5
            int time = stack.getUseDuration(guest);
            //? else
            //~ int time = stack.getUseDuration();
            //? end
            Probe.check(kind.equals(dish.drink() ? "DRINK" : "EAT") && time == 32, dish + " is used as " + kind + " for " + time);
            Probe.check(stack.is(ChlorisVersionBridge.tag(Registries.ITEM, "eating/" + dish.style.path())), dish + " has no eating tag");
            stack.finishUsingItem(level, guest);
            if (dish.comfort != null) {
                Probe.check(ChlorisVersionBridge.has(guest, ChlorisEffects.of(dish.comfort)), dish + " has no effect");
            }
            guest.removeAllEffects();
        }
        Probe.check(DishItem.vessel(Dish.LAVENDER_CALMING_TEA) == ChlorisFoods.TEA_CUP.get(), "tea comes in no cup");
        guest.discard();
    }

    private static void comforts(ServerLevel level) {
        ArmorStand guest = guest(level);
        guest.setHealth(4);
        Comforts.feel(Comfort.BOTANICAL_VITALITY, level, guest);
        Probe.check(guest.getHealth() == 5, "vitality does not heal");
        //? if >=1.21.5
        guest.addEffect(new net.minecraft.world.effect.MobEffectInstance(MobEffects.NAUSEA, 200));
        Comforts.feel(Comfort.SOOTHING_CALM, level, guest);
        Probe.check(!guest.hasEffect(MobEffects.NAUSEA), "calm leaves the nausea");
        //? else
        //~ guest.addEffect(new net.minecraft.world.effect.MobEffectInstance(MobEffects.CONFUSION, 200));
        //~ Comforts.feel(Comfort.SOOTHING_CALM, level, guest);
        //~ Probe.check(!guest.hasEffect(MobEffects.CONFUSION), "calm leaves the nausea");
        //? end
        guest.setTicksFrozen(100);
        Comforts.feel(Comfort.WARMING_COMFORT, level, guest);
        Probe.check(guest.getTicksFrozen() == 0, "warmth leaves the frost");
        guest.setRemainingFireTicks(100);
        Comforts.feel(Comfort.COOLING_COMFORT, level, guest);
        Probe.check(guest.getRemainingFireTicks() == 80, "cooling leaves the fire at " + guest.getRemainingFireTicks());
        BlockPos middle = guest.blockPosition();
        for (int x = -3; x <= 3; x++) {
            for (int z = -3; z <= 3; z++) {
                level.setBlock(middle.offset(x, -1, z), Blocks.FARMLAND.defaultBlockState().setValue(FarmBlock.MOISTURE, 7), 2);
                level.setBlock(middle.offset(x, 0, z), ChlorisCrops.block(Crop.STRAWBERRY).defaultBlockState(), 2);
            }
        }
        for (int i = 0; i < 200; i++) {
            Comforts.feel(Comfort.GREEN_THUMB, level, guest);
        }
        int grown = 0;
        for (BlockPos pos : BlockPos.betweenClosed(middle.offset(-3, 0, -3), middle.offset(3, 0, 3))) {
            grown += level.getBlockState(pos).is(ChlorisCrops.block(Crop.STRAWBERRY)) ? level.getBlockState(pos).getValue(CropBase.STEP) : 0;
        }
        Probe.check(grown > 5, "the green thumb helps only " + grown + " times");
        guest.discard();
    }

    /** Sowing, picking and a real meal of a player in survival mode. */
    private static void player(ServerLevel level, ServerPlayer player) throws InterruptedException {
        BlockPos stand = new BlockPos(16, Y, 16);
        Probe.on(() -> {
            for (int x = 0; x < 32; x++) {
                for (int z = 0; z < 32; z++) {
                    level.setBlock(new BlockPos(x, Y - 1, z), Blocks.STONE.defaultBlockState(), 2);
                }
            }
            player.setGameMode(GameType.SURVIVAL);
            player.getInventory().clearContent();
            player.removeAllEffects();
            player.teleportTo(stand.getX() + 0.5, Y, stand.getZ() + 0.5);
        });
        Thread.sleep(1200);
        Probe.on(() -> {
            for (Crop crop : Crop.values()) {
                BlockPos pos = stand.offset(2, 0, 0);
                level.setBlock(pos.below(), soil(crop), 2);
                level.setBlock(pos, crop.kind == Crop.Kind.WATER ? Blocks.WATER.defaultBlockState() : Blocks.AIR.defaultBlockState(), 2);
                Probe.click(level, player, pos.below(), new ItemStack(ChlorisCrops.seed(crop)));
                BlockState state = level.getBlockState(pos);
                Probe.check(state.is(ChlorisCrops.block(crop)) && player.getMainHandItem().isEmpty(), crop + " cannot be sown, " + state);
                if (state.is(ChlorisCrops.block(crop))) {
                    level.setBlock(pos, state.setValue(CropBase.STEP, Crop.OLDEST), 2);
                    Probe.click(level, player, pos, ItemStack.EMPTY);
                    Probe.check(lying(level, ChlorisCrops.fruit(crop)) >= 2 && level.getBlockState(pos).getValue(CropBase.STEP) == crop.picked(),
                            crop + " cannot be picked, " + level.getBlockState(pos));
                }
                level.getEntitiesOfClass(ItemEntity.class, PLACE).forEach(ItemEntity::discard);
                level.setBlock(pos, Blocks.AIR.defaultBlockState(), 2);
            }
            player.getInventory().clearContent();
            player.getFoodData().setFoodLevel(6);
            player.awardStat(Stats.CUSTOM.get(Stats.TIME_SINCE_REST), 90000);
        });
        meal(level, player, Dish.LAVENDER_CALMING_TEA);
        Probe.within("calm does not count as rest", () -> player.getStats().getValue(Stats.CUSTOM.get(Stats.TIME_SINCE_REST)) < 100);
        meal(level, player, Dish.LOTUS_TRUFFLE_SOUP);
        meal(level, player, Dish.STARFRUIT_COOLER);
        meal(level, player, Dish.STRAWBERRY_CREAM_TART);
        Probe.on(() -> {
            player.getInventory().clearContent();
            player.removeAllEffects();
            player.setGameMode(GameType.CREATIVE);
        });
    }

    /** Starts to eat like a click does and waits for the game to finish it. */
    private static void meal(ServerLevel level, ServerPlayer player, Dish dish) throws InterruptedException {
        Item vessel = DishItem.vessel(dish);
        int[] start = {0};
        eating = true;
        Thread.sleep(300);
        Probe.on(() -> {
            player.getInventory().clearContent();
            player.getFoodData().setFoodLevel(6);
            ItemStack stack = new ItemStack(ChlorisFoods.of(dish), 2);
            player.setItemInHand(InteractionHand.MAIN_HAND, stack);
            player.gameMode.useItem(player, level, stack, InteractionHand.MAIN_HAND);
            Probe.check(player.isUsingItem(), dish + " cannot be started");
            start[0] = player.tickCount;
        });
        Probe.within(dish + " is not eaten", () -> player.getInventory().countItem(ChlorisFoods.of(dish)) == 1);
        eating = false;
        Probe.on(() -> {
            Probe.check(player.getFoodData().getFoodLevel() == 6 + dish.nutrition, dish + " feeds up to " + player.getFoodData().getFoodLevel());
            Probe.check(vessel == null || player.getInventory().countItem(vessel) == 1, dish + " leaves nothing");
            Probe.check(player.tickCount - start[0] >= 30, dish + " was eaten in " + (player.tickCount - start[0]));
            player.stopUsingItem();
        });
        Thread.sleep(300);
    }
}
