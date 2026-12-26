/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * What lies on a table or in a stone oven, up to four plates in one entity.
 * In: stacks from block/SofraBlock and block/StoneOvenBlock, bites of players. Out: full guests, baked bread, drops.
 * INVARIANT: a plate holds exactly one item. It is saved with the world and falls down when the block is gone.
 * INVARIANT: the food itself says what it does, the last bite calls the same method as a meal from the hand.
 * INVARIANT: an empty table goes away once nobody can join the last meal any more.
 */
package woldan.chloris.entity;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.BiConsumer;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.AABB;
import woldan.chloris.Chloris;
import woldan.chloris.block.PlantEffects;
import woldan.chloris.block.StoneOvenBlock;
import woldan.chloris.core.BiteStyle;
import woldan.chloris.core.ChlorisConfig;
import woldan.chloris.core.Comfort;
import woldan.chloris.core.Dish;
import woldan.chloris.core.KitchenRules;
import woldan.chloris.platform.ChlorisVersionBridge;
import woldan.chloris.platform.QuietEntity;
import woldan.chloris.registry.ChlorisBlocks;
import woldan.chloris.registry.ChlorisEffects;
import woldan.chloris.registry.ChlorisEntities;
import woldan.chloris.registry.ChlorisFoods;
import woldan.chloris.registry.ChlorisSounds;
import woldan.chloris.registry.ChlorisTags;

public final class LaidTable extends QuietEntity {
    private static final List<EntityDataAccessor<ItemStack>> PLATES = List.of(plate(), plate(), plate(), plate());
    private static final EntityDataAccessor<Integer> EATEN = SynchedEntityData.defineId(LaidTable.class, EntityDataSerializers.INT);
    /** Ticks between two looks at the block below. */
    private static final int GLANCE = 5;
    private static final String RAW = "raw_";

    // All of this is known to the server only and starts anew after a restart
    private final UUID[] eaters = new UUID[KitchenRules.SEATS];
    private final long[] bitten = new long[KitchenRules.SEATS];
    private final int[] baking = new int[KitchenRules.SEATS];
    private final Map<Player, Long> guests = new HashMap<>();

    public LaidTable(EntityType<? extends LaidTable> type, Level level) {
        super(type, level);
        noPhysics = true;
        setNoGravity(true);
    }

    private static EntityDataAccessor<ItemStack> plate() {
        return SynchedEntityData.defineId(LaidTable.class, EntityDataSerializers.ITEM_STACK);
    }

    @Override
    protected void defaults(Defaults defaults) {
        PLATES.forEach(plate -> defaults.set(plate, ItemStack.EMPTY));
        defaults.set(EATEN, 0);
    }

    @Override
    protected void keep(BiConsumer<String, ItemStack> shelf) {
        for (int seat = 0; seat < KitchenRules.SEATS; seat++) {
            shelf.accept("plate" + seat, plate(seat));
        }
    }

    @Override
    protected void recall(Function<String, ItemStack> shelf) {
        for (int seat = 0; seat < KitchenRules.SEATS; seat++) {
            entityData.set(PLATES.get(seat), shelf.apply("plate" + seat));
        }
    }

    /** What lies on the block at this place, null for nothing. */
    public static LaidTable at(Level level, BlockPos pos) {
        for (LaidTable table : level.getEntitiesOfClass(LaidTable.class, new AABB(pos))) {
            if (table.isAlive() && table.blockPosition().equals(pos)) {
                return table;
            }
        }
        return null;
    }

    public static LaidTable lay(ServerLevel level, BlockPos pos, double height) {
        LaidTable table = new LaidTable(ChlorisEntities.LAID_TABLE.get(), level);
        table.setPos(pos.getX() + 0.5, pos.getY() + height, pos.getZ() + 0.5);
        level.addFreshEntity(table);
        return table;
    }

    /** What the oven makes of something raw, empty when it does nothing with it. */
    public static ItemStack baked(ItemStack raw) {
        if (raw.is(Items.POTATO)) {
            return new ItemStack(Items.BAKED_POTATO);
        }
        var name = BuiltInRegistries.ITEM.getKey(raw.getItem());
        Dish dish = name.getNamespace().equals(Chloris.ID) && name.getPath().startsWith(RAW) ? Dish.of(name.getPath().substring(RAW.length())) : null;
        return dish == null ? ItemStack.EMPTY : new ItemStack(ChlorisFoods.of(dish));
    }

    public ItemStack plate(int seat) {
        return entityData.get(PLATES.get(seat));
    }

    /** Bites that are missing. */
    public int eaten(int seat) {
        return KitchenRules.bites(entityData.get(EATEN), seat);
    }

    /** The first free plate in this order, -1 for none. */
    public int free(int... order) {
        for (int seat : order) {
            if (plate(seat).isEmpty()) {
                return seat;
            }
        }
        return -1;
    }

    /** The first plate with something on it in this order, -1 for none. */
    public int full(int... order) {
        for (int seat : order) {
            if (!plate(seat).isEmpty()) {
                return seat;
            }
        }
        return -1;
    }

    /** Something that can leave the oven, what is still raw only if raw is set. */
    public int ready(boolean raw) {
        int found = -1;
        for (int seat = KitchenRules.SEATS - 1; seat >= 0; seat--) {
            if (!plate(seat).isEmpty() && (raw || baked(plate(seat)).isEmpty())) {
                found = seat;
            }
        }
        return found;
    }

    private void set(int seat, ItemStack stack, int bites) {
        entityData.set(PLATES.get(seat), stack);
        entityData.set(EATEN, KitchenRules.withBites(entityData.get(EATEN), seat, bites));
    }

    // ---------------------------------------------------------------- server

    public void serve(int seat, ItemStack stack) {
        set(seat, stack, 0);
        eaters[seat] = null;
        baking[seat] = 0;
        PlantEffects.play(level(), blockPosition(), ChlorisSounds.KITCHEN_PLATE.get(), 0.7F, 0.95F + random.nextFloat() * 0.1F);
    }

    /** Gives a plate back to a player. */
    public void back(Player player, int seat) {
        ItemStack stack = plate(seat).copy();
        set(seat, ItemStack.EMPTY, 0);
        PlantEffects.give(player, stack);
        PlantEffects.play(level(), blockPosition(), ChlorisSounds.KITCHEN_PLATE.get(), 0.5F, 1.2F);
    }

    /** One bite, if the last one is swallowed, the player is hungry and nobody else is eating from this plate. */
    public void bite(Player player, int seat) {
        long now = level().getGameTime();
        ItemStack stack = plate(seat);
        boolean own = player.getUUID().equals(eaters[seat]);
        long since = now - bitten[seat];
        if (since < KitchenRules.BITE_TICKS && eaters[seat] != null || !own && eaten(seat) > 0 && eaters[seat] != null && since < KitchenRules.PATIENCE
                || !ChlorisVersionBridge.hungry(player, stack) || !(level() instanceof ServerLevel server)) {
            return;
        }
        int bites = (own ? eaten(seat) : 0) + 1;
        eaters[seat] = player.getUUID();
        bitten[seat] = now;
        taste(server, stack, seat, bites);
        if (bites < KitchenRules.BITES) {
            set(seat, stack, bites);
            return;
        }
        Item food = stack.getItem();
        set(seat, ItemStack.EMPTY, 0);
        ItemStack left = stack.copy().finishUsingItem(server, player);
        // In creative mode the food itself comes back
        if (!left.isEmpty() && !left.is(food)) {
            PlantEffects.give(player, left);
        }
        guests.put(player, now);
        share(server, now);
    }

    private void taste(ServerLevel level, ItemStack stack, int seat, int bite) {
        BiteStyle style = style(stack);
        SoundEvent sound = switch (style) {
            case CRUNCHY_SOLID -> ChlorisSounds.BITE_CRUNCHY.get();
            case SOFT_PASTRY -> ChlorisSounds.BITE_SOFT.get();
            case JUICY_FRUIT -> ChlorisSounds.BITE_JUICY.get();
            case HOT_DRINK_TEA -> ChlorisSounds.SIP.get();
            case SOUP_BOWL -> ChlorisSounds.SPOON.get();
        };
        PlantEffects.play(level, blockPosition(), sound, 0.6F, 1.1F - 0.05F * bite + random.nextFloat() * 0.1F);
        if (style != BiteStyle.HOT_DRINK_TEA) {
            level.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, stack.copy()), getX() + KitchenRules.seatX(seat) * 0.21, getY() + 0.12,
                    getZ() + KitchenRules.seatZ(seat) * 0.21, 3, 0.04, 0.02, 0.04, 0.02);
        }
    }

    private static BiteStyle style(ItemStack stack) {
        String path = BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath();
        Dish dish = Dish.of(path);
        return dish != null ? dish.style : BiteStyle.guess(path, stack.getUseAnimation().name().equals("DRINK"));
    }

    /** Everybody who ate here or at a table beside it within the last minute gets the blessing, once there are two. A villager close by is company too. */
    private void share(ServerLevel level, long now) {
        if (!ChlorisConfig.Table.SHARED.get()) {
            return;
        }
        Set<Player> here = new HashSet<>();
        for (LaidTable table : level.getEntitiesOfClass(LaidTable.class, getBoundingBox().inflate(1.5))) {
            table.guests.forEach((guest, when) -> {
                if (now - when <= KitchenRules.COMPANY && !guest.isRemoved() && guest.isAlive() && guest.distanceToSqr(this) <= 64.0) {
                    here.add(guest);
                }
            });
        }
        boolean visited = !level.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(4.0), one -> one.getType().is(ChlorisTags.GUESTS)).isEmpty();
        if (here.isEmpty() || here.size() < 2 && !visited) {
            return;
        }
        for (Player player : here) {
            player.addEffect(ChlorisVersionBridge.effect(ChlorisEffects.of(Comfort.SHARED_TABLE), KitchenRules.COMPANY_SECONDS * 20));
        }
        PlantEffects.play(level, blockPosition(), ChlorisSounds.KITCHEN_COMPANY.get(), 0.7F, 1.0F);
        level.sendParticles(ParticleTypes.HEART, getX(), getY() + 0.5, getZ(), 4, 0.3, 0.15, 0.3, 0.0);
    }

    @Override
    public void tick() {
        if (!(level() instanceof ServerLevel level)) {
            steam();
            return;
        }
        if ((tickCount + getId()) % GLANCE != 0) {
            return;
        }
        BlockState state = level.getBlockState(blockPosition());
        boolean oven = state.getBlock() instanceof StoneOvenBlock;
        if (!oven && !state.is(ChlorisBlocks.SOFRA.get())) {
            for (int seat = 0; seat < KitchenRules.SEATS; seat++) {
                Containers.dropItemStack(level, getX(), getY(), getZ(), plate(seat).copy());
                set(seat, ItemStack.EMPTY, 0);
            }
            discard();
            return;
        }
        if (oven && state.getValue(BlockStateProperties.LIT)) {
            bake(level);
        }
        long now = level.getGameTime();
        guests.entrySet().removeIf(guest -> guest.getKey().isRemoved() || now - guest.getValue() > KitchenRules.COMPANY);
        if (guests.isEmpty() && full(0, 1, 2, 3) < 0) {
            discard();
        }
    }

    private void bake(ServerLevel level) {
        for (int seat = 0; seat < KitchenRules.SEATS; seat++) {
            ItemStack result = baked(plate(seat));
            baking[seat] = result.isEmpty() ? 0 : baking[seat] + GLANCE;
            if (baking[seat] >= KitchenRules.BAKING) {
                baking[seat] = 0;
                set(seat, result, 0);
                PlantEffects.play(level, blockPosition(), ChlorisSounds.KITCHEN_BAKED.get(), 0.7F, 1.0F);
            }
        }
    }

    // ---------------------------------------------------------------- client

    /** A wisp above whatever is hot. */
    private void steam() {
        int seat = random.nextInt(KitchenRules.SEATS * 3);
        if (seat >= KitchenRules.SEATS || plate(seat).isEmpty()) {
            return;
        }
        String path = BuiltInRegistries.ITEM.getKey(plate(seat).getItem()).getPath();
        Dish dish = Dish.of(path);
        if ((dish != null ? dish.hot : BiteStyle.warm(path)) && ChlorisConfig.Ambience.grains(random.nextDouble()) > 0) {
            level().addParticle(ChlorisVersionBridge.dust(0xF2F2F6, 0.25F + random.nextFloat() * 0.2F), getX() + KitchenRules.seatX(seat) * 0.21,
                    getY() + 0.25, getZ() + KitchenRules.seatZ(seat) * 0.21, 0.0, 0.3, 0.0);
        }
    }

    @Override
    public PushReaction getPistonPushReaction() {
        return PushReaction.IGNORE;
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return distance < 40.0 * 40.0;
    }
}
