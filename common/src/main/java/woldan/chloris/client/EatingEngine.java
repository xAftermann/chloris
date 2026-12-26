/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * Knows who eats what and plays bites, crumbs, juice and steam at the right moment.
 * In: every client tick and the crumbs the game wants to throw. Out: particles and sounds, on this client only.
 * INVARIANT: one sound and one burst per moment of core/BiteStyle. The regular munching of the game is left out for the same food.
 * INVARIANT: sounds only for the own player, the server already sends those of the others.
 * INVARIANT: nothing is sent and nothing about the meal itself changes, so it is safe on every server.
 */
package woldan.chloris.client;

import java.util.EnumMap;
import java.util.IdentityHashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import woldan.chloris.Chloris;
import woldan.chloris.compat.Neighbors;
import woldan.chloris.core.BiteStyle;
import woldan.chloris.core.ChlorisConfig;
import woldan.chloris.core.Crop;
import woldan.chloris.core.Dish;
import woldan.chloris.core.MealCurve;
import woldan.chloris.core.Serving;
import woldan.chloris.platform.ChlorisVersionBridge;
import woldan.chloris.platform.client.UseLook;
import woldan.chloris.platform.client.Wisp;
import woldan.chloris.registry.ChlorisSounds;

public final class EatingEngine {
    private static final double SIGHT = 32.0;
    private static final Map<BiteStyle, TagKey<Item>> TAGS = new EnumMap<>(BiteStyle.class);
    /** Colors of the juice of fruit from the game. */
    private static final Map<String, int[]> JUICE = Map.of("melon_slice", new int[] {0xE8402E, 0xF88A6A}, "sweet_berries", new int[] {0xB81E2C, 0xE86A5A},
            "glow_berries", new int[] {0xF0A030, 0xFFE08A}, "chorus_fruit", new int[] {0x9A6AA8, 0xD8B8E0},
            "prickly_pear_fruit", new int[] {0xD83A6A, 0xF89AB0});
    private static final int[] PLAIN = {0xE86A3C, 0xF8C080};
    /** Names never change, so the words of an item are read once. */
    private static final Map<Item, Look> LOOKS = new IdentityHashMap<>();
    /** How far every player was one tick ago. */
    private static final Map<Player, Double> LAST = new java.util.WeakHashMap<>();

    static {
        for (BiteStyle style : BiteStyle.values()) {
            TAGS.put(style, ChlorisVersionBridge.tag(Registries.ITEM, "eating/" + style.path()));
        }
    }

    /** What is known about an item from its name. style is null when only the guess is left, tags may know better. */
    private record Look(BiteStyle style, BiteStyle eaten, boolean warm, int[] colors) {
    }

    private EatingEngine() {
    }

    private static Look look(ItemStack stack) {
        return LOOKS.computeIfAbsent(stack.getItem(), item -> {
            String path = UseLook.path(stack);
            if (UseLook.namespace(stack).equals(Chloris.ID)) {
                Dish dish = Dish.of(path);
                if (dish != null) {
                    return new Look(dish.style, dish.style, dish.hot, new int[] {dish.main, dish.second});
                }
                Crop crop = Crop.of(path);
                if (crop != null) {
                    return new Look(BiteStyle.JUICY_FRUIT, BiteStyle.JUICY_FRUIT, false, new int[] {crop.skin, crop.flesh});
                }
            }
            return new Look(null, BiteStyle.guess(path, false), BiteStyle.warm(path), JUICE.getOrDefault(path, PLAIN));
        });
    }

    /** The two colors of a food, for its drops and for what lies in a bowl or a glass. */
    static int[] colors(ItemStack stack) {
        return look(stack).colors;
    }

    /** How this item is eaten or drunk, null when it is neither or when the player switched the animation off. */
    public static BiteStyle style(ItemStack stack) {
        if (stack.isEmpty() || !ChlorisConfig.Eating.ENABLED.get()) {
            return null;
        }
        String kind = UseLook.kind(stack);
        if (!kind.equals("DRINK") && !kind.equals("EAT")) {
            return null;
        }
        String from = UseLook.namespace(stack);
        if (!(from.equals(Chloris.ID) ? ChlorisConfig.Eating.CHLORIS_FOOD : from.equals("minecraft") ? ChlorisConfig.Eating.VANILLA_FOOD
                : ChlorisConfig.Eating.MODDED_FOOD).get()) {
            return null;
        }
        BiteStyle style = nature(stack);
        return ChlorisConfig.Eating.on(style) ? style : null;
    }

    /** How this is eaten or drunk, whatever the settings say. */
    static BiteStyle nature(ItemStack stack) {
        Look look = look(stack);
        BiteStyle style = look.style;
        if (style == null) {
            style = UseLook.kind(stack).equals("DRINK") ? BiteStyle.HOT_DRINK_TEA : look.eaten;
            for (Map.Entry<BiteStyle, TagKey<Item>> tag : TAGS.entrySet()) {
                if (stack.is(tag.getValue())) {
                    style = tag.getKey();
                    break;
                }
            }
        }
        return style;
    }

    /** The style of what a player eats at this moment, null for nothing. */
    public static BiteStyle eating(LivingEntity entity) {
        return entity instanceof Player && entity.isUsingItem() ? style(entity.getUseItem()) : null;
    }

    public static void tick(Minecraft game) {
        if (game.level == null || game.player == null || game.isPaused()) {
            return;
        }
        for (Player player : game.level.players()) {
            if (player != game.player && player.distanceToSqr(game.player) > SIGHT * SIGHT) {
                continue;
            }
            BiteStyle style = eating(player);
            if (style == null) {
                LAST.remove(player);
            } else {
                double now = UseLook.progress(player, player.getUseItem(), 1.0F);
                double before = LAST.getOrDefault(player, 0.0);
                // A new item of the same kind starts from the beginning again
                before = now < before ? 0.0 : before;
                LAST.put(player, now);
                Serving serving = player == game.player || OutsideMeal.wanted(player) ? MealTable.serving(player.getUseItem(), style) : null;
                int bites = serving == null ? style.bites() : serving.bites(style);
                for (int i = 0; i < bites; i++) {
                    double moment = serving == null ? style.moment(i) : serving.moment(style, i);
                    if (before < moment && now >= moment) {
                        bite(game, player, player.getUseItem(), style, i);
                    }
                }
                if (serving != null && serving.tool() && !serving.bread() && MealCurve.move(serving, style, now).bites() > MealCurve.move(serving, style, before).bites()) {
                    // Steel on glaze when the fork or the spoon reaches the food
                    play(game, player, ChlorisSounds.CLINK.get(), 0.16F, 1.25F + player.getRandom().nextFloat() * 0.25F);
                }
            }
            steam(game, player);
        }
    }

    /** The game wants to throw crumbs and munch. True when Chloris does that at its own moments. */
    public static boolean replaces(LivingEntity entity, ItemStack stack, int count) {
        if (!entity.level().isClientSide() || !(entity instanceof Player player) || style(stack) == null) {
            return false;
        }
        if (count >= 16) {
            finish(player, stack, style(stack));
        }
        return true;
    }

    // ---------------------------------------------------------------- moments

    private static void bite(Minecraft game, Player player, ItemStack stack, BiteStyle style, int number) {
        RandomSource random = player.getRandom();
        SoundEvent sound = switch (style) {
            case CRUNCHY_SOLID -> ChlorisSounds.BITE_CRUNCHY.get();
            case SOFT_PASTRY -> ChlorisSounds.BITE_SOFT.get();
            case JUICY_FRUIT -> ChlorisSounds.BITE_JUICY.get();
            case HOT_DRINK_TEA -> ChlorisSounds.SIP.get();
            case SOUP_BOWL -> ChlorisSounds.SPOON.get();
        };
        // The pitch falls a little from bite to bite, the mouth gets fuller
        play(game, player, sound, 0.55F + random.nextFloat() * 0.15F, 1.08F - 0.05F * number + (random.nextFloat() - 0.5F) * 0.12F);
        switch (style) {
            case CRUNCHY_SOLID -> crumbs(player, stack, 7, 0.10);
            case SOFT_PASTRY -> crumbs(player, stack, 4, 0.05);
            case JUICY_FRUIT -> {
                crumbs(player, stack, 2, 0.06);
                juice(player, look(stack).colors, 7);
            }
            case SOUP_BOWL -> juice(player, look(stack).colors, 2);
            case HOT_DRINK_TEA -> {
            }
        }
    }

    private static void finish(Player player, ItemStack stack, BiteStyle style) {
        Minecraft game = Minecraft.getInstance();
        float pitch = 0.95F + player.getRandom().nextFloat() * 0.1F;
        // After a drink the server sends the last gulp itself
        if (style.liquid()) {
            play(game, player, ChlorisSounds.CLINK.get(), 0.35F, pitch + 0.1F);
        } else {
            play(game, player, ChlorisSounds.SWALLOW.get(), 0.4F, pitch);
            crumbs(player, stack, style == BiteStyle.SOFT_PASTRY ? 5 : 8, 0.08);
        }
    }

    private static void play(Minecraft game, Player player, SoundEvent sound, float volume, float pitch) {
        float loud = volume * (float) ChlorisConfig.Ambience.SOUNDS.get();
        if (player == game.player && game.level != null && loud > 0.0F) {
            boolean submerged = player.isUnderWater();
            Vec3 mouth = mouth(player);
            game.level.playLocalSound(mouth.x, mouth.y, mouth.z, sound, SoundSource.PLAYERS, Neighbors.volume(loud, submerged),
                    Neighbors.pitch(pitch, submerged), false);
        }
    }

    // ---------------------------------------------------------------- particles

    private static Vec3 mouth(Player player) {
        Vec3 view = player.getViewVector(1.0F);
        return player.getEyePosition().add(view.scale(0.60)).add(0.0, -0.26, 0.0);
    }

    /** ambience.particleDensity turns 7 into more, less or none, the rest behind the comma is a chance. */
    private static int amount(RandomSource random, double count) {
        double wanted = count * ChlorisConfig.Ambience.PARTICLES.get();
        int whole = (int) wanted;
        return whole + (random.nextDouble() < wanted - whole ? 1 : 0);
    }

    /** Small pieces of the picture of the food, so the colors are always right. */
    private static void crumbs(Player player, ItemStack stack, int count, double force) {
        Minecraft game = Minecraft.getInstance();
        if (!Wisp.wanted(game)) {
            return;
        }
        RandomSource random = player.getRandom();
        Vec3 mouth = mouth(player);
        Vec3 view = player.getViewVector(1.0F);
        ItemStack piece = stack.copyWithCount(1);
        for (int i = amount(random, count); i > 0; i--) {
            Vec3 place = mouth.add((random.nextDouble() - 0.5) * 0.16, (random.nextDouble() - 0.5) * 0.08, (random.nextDouble() - 0.5) * 0.16);
            Wisp.crumb(game, piece, place, view.x * force * 0.6 + (random.nextDouble() - 0.5) * force,
                    random.nextDouble() * force + 0.04, view.z * force * 0.6 + (random.nextDouble() - 0.5) * force);
        }
    }

    private static void juice(Player player, int[] colors, int count) {
        Level level = player.level();
        RandomSource random = player.getRandom();
        Vec3 mouth = mouth(player);
        for (int i = amount(random, count); i > 0; i--) {
            level.addParticle(ChlorisVersionBridge.dust(colors[random.nextInt(colors.length)], 0.28F + random.nextFloat() * 0.22F),
                    mouth.x + (random.nextDouble() - 0.5) * 0.22, mouth.y - random.nextDouble() * 0.10, mouth.z + (random.nextDouble() - 0.5) * 0.22,
                    (random.nextDouble() - 0.5) * 0.6, -0.4 - random.nextDouble() * 0.6, (random.nextDouble() - 0.5) * 0.6);
        }
    }

    /** Wisps above a hot cup or bowl, in the hand and at the mouth. */
    private static void steam(Minecraft game, Player player) {
        double density = ChlorisConfig.Ambience.PARTICLES.get();
        if (density <= 0.0 || player.isInvisible() || player.isUnderWater() || !Wisp.wanted(game)) {
            return;
        }
        RandomSource random = player.getRandom();
        for (HumanoidArm arm : HumanoidArm.values()) {
            ItemStack stack = arm == player.getMainArm() ? player.getMainHandItem() : player.getOffhandItem();
            if (stack.isEmpty() || !look(stack).warm || random.nextDouble() > 0.24 * density) {
                continue;
            }
            BiteStyle style = player.getUseItem() == stack ? eating(player) : null;
            Vec3 place = style == null ? hand(game, player, arm) : plate(game, player, stack, style) ? lap(player) : mouth(player);
            Wisp.rise(game, place.x + (random.nextDouble() - 0.5) * 0.08, place.y, place.z + (random.nextDouble() - 0.5) * 0.08, random);
        }
    }

    /** Whether the food stands on a plate before the chest of somebody seen from outside, only the fork is at the mouth. */
    private static boolean plate(Minecraft game, Player player, ItemStack stack, BiteStyle style) {
        Serving serving = OutsideMeal.wanted(player) && !(player == game.player && game.options.getCameraType().isFirstPerson()) ? MealTable.serving(stack, style) : null;
        return serving != null && serving.tool();
    }

    private static Vec3 lap(Player player) {
        double turn = Math.toRadians(player.yBodyRot);
        return player.position().add(-Math.sin(turn) * 0.52, player.getBbHeight() * 0.66, Math.cos(turn) * 0.52);
    }

    /** Roughly above what a hand holds, as this client sees it. */
    private static Vec3 hand(Minecraft game, Player player, HumanoidArm arm) {
        double side = arm == HumanoidArm.RIGHT ? 1.0 : -1.0;
        if (player == game.player && game.options.getCameraType().isFirstPerson()) {
            Vec3 view = player.getViewVector(1.0F);
            double turn = Math.toRadians(player.getYRot());
            Vec3 out = new Vec3(-Math.cos(turn), 0.0, -Math.sin(turn)).scale(side * 0.40);
            Vec3 up = out.cross(view).normalize().scale(side);
            if (MealTable.carried(arm == player.getMainArm() ? player.getMainHandItem() : player.getOffhandItem()) != null) {
                // The dish stands further out than the flat picture
                return player.getEyePosition().add(view).add(out.scale(1.7)).add(up.scale(-0.30));
            }
            return player.getEyePosition().add(view.scale(0.72)).add(out).add(up.scale(-0.16));
        }
        double turn = Math.toRadians(player.yBodyRot);
        if (OutsideMeal.wanted(player) && MealTable.carried(arm == player.getMainArm() ? player.getMainHandItem() : player.getOffhandItem()) != null) {
            // Above the dish on the raised hand
            return player.position().add(-Math.cos(turn) * side * 0.28 - Math.sin(turn) * 0.60, player.getBbHeight() * 0.68,
                    -Math.sin(turn) * side * 0.28 + Math.cos(turn) * 0.60);
        }
        return player.position().add(-Math.cos(turn) * side * 0.36 - Math.sin(turn) * 0.42, player.getBbHeight() * 0.56,
                -Math.sin(turn) * side * 0.36 + Math.cos(turn) * 0.42);
    }
}
