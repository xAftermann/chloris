/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * Decides when the own player sees a laid table instead of the hand of the game, and which food is on it.
 * Before the meal the same dish is carried in the hand, and from there it comes to the middle.
 * In: what is held or eaten and how far it is. Out: a Portion and a Move for client/MealScene, which draws them.
 * INVARIANT: false means that nothing was drawn and the hand of the game stays.
 * INVARIANT: only a look, the item, its time and the server know nothing of it.
 */
package woldan.chloris.client;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import woldan.chloris.Chloris;
import woldan.chloris.core.BiteStyle;
import woldan.chloris.core.ChlorisConfig;
import woldan.chloris.core.Dish;
import woldan.chloris.core.MealCurve;
import woldan.chloris.core.Portion;
import woldan.chloris.core.Serving;
import woldan.chloris.core.Tone;
import woldan.chloris.platform.client.HandScene;
import woldan.chloris.platform.client.Pen;
import woldan.chloris.platform.client.UseLook;

public final class MealTable {
    /** The look of every food seen so far. */
    private static final Map<String, Portion> FOODS = new HashMap<>();
    private static Object packs;
    private static long looked = Long.MIN_VALUE;
    /** How far the last meal had come to the middle and when that was, a meal that is stopped goes back from there. */
    private static double lifted;
    private static long liftedAt;

    private MealTable() {
    }

    /** The serving of a stack, null when the table is switched off or the food stays in the hand as the game draws it. */
    public static Serving serving(ItemStack stack, BiteStyle style) {
        return style == null || !ChlorisConfig.Eating.TABLE.get() ? null : Serving.of(UseLook.path(stack), style);
    }

    /** The serving of a stack that is shown as a dish while it is only held, null for the picture of the game. A plate that is planted or built with would be odd. */
    static Serving carried(ItemStack stack) {
        Serving serving = stack.isEmpty() || !ChlorisConfig.Eating.CARRIED.get() ? null : serving(stack, EatingEngine.style(stack));
        return serving != Serving.HAND && stack.getItem() instanceof BlockItem ? null : serving;
    }

    private static double side(AbstractClientPlayer player, InteractionHand hand) {
        // 1 for the right arm, -1 for the left one
        return player.getMainArm() == HumanoidArm.RIGHT == (hand == InteractionHand.MAIN_HAND) ? 1.0 : -1.0;
    }

    /** True when the table or the carried dish is there and the game must not draw this hand. sink and swing are the ones of the game. */
    public static boolean draw(HandScene scene, AbstractClientPlayer player, float partial, InteractionHand hand, ItemStack held, float sink, float swing) {
        if (player.isInvisible() || player.isScoping() || player != Minecraft.getInstance().player) {
            return false;
        }
        return player.isUsingItem() && meal(scene, player, partial, hand) || carry(scene, player, hand, held, sink, swing);
    }

    private static boolean carry(HandScene scene, AbstractClientPlayer player, InteractionHand hand, ItemStack stack, float sink, float swing) {
        Serving serving = carried(stack);
        if (serving == null) {
            return false;
        }
        Portion food = food(stack, serving);
        if (!food.known()) {
            return false;
        }
        double side = side(player, hand);
        double back = Math.max(0.0, lifted * (1.0 - (System.nanoTime() - liftedAt) / 2.5e8));
        scene.follow(side, sink, swing);
        MealScene.set(scene, food, EatingEngine.style(stack), new MealCurve.Move(back, 0.0, back, 0, 0, 0.0), side, true);
        scene.end();
        return true;
    }

    private static boolean meal(HandScene scene, AbstractClientPlayer player, float partial, InteractionHand hand) {
        ItemStack stack = player.getUseItem();
        BiteStyle style = EatingEngine.style(stack);
        Serving serving = serving(stack, style);
        if (serving == null) {
            return false;
        }
        Portion food = food(stack, serving);
        if (!food.known()) {
            return false;
        }
        if (hand == player.getUsedItemHand()) {
            MealCurve.Move move = MealCurve.move(serving, style, UseLook.progress(player, stack, partial));
            lifted = Math.min(1.0, move.raise());
            liftedAt = System.nanoTime();
            MealScene.set(scene, food, style, move, side(player, hand), carried(stack) != null);
        }
        return true;
    }

    /** One plate on a table in the world. bare is without a plate, as in the oven. */
    record Laid(Portion food, double eaten, boolean bare, boolean fine) {
    }

    /** fine is for tables close by. A bowl or a pan stands in the oven too, everything else lies there as it is. */
    static Laid laid(ItemStack stack, double eaten, boolean oven, boolean fine) {
        Serving serving = Serving.of(UseLook.path(stack), EatingEngine.nature(stack));
        boolean bare = oven && (serving == null || !serving.deep() && serving != Serving.PAN);
        return new Laid(food(stack, bare ? Serving.FORK : serving), eaten, bare, fine);
    }

    /** Stands on the ground around the middle, its near side to the front. lines is for glass that cannot be seen through. */
    static void draw(Pen pen, Laid laid, boolean lines) {
        MealScene.laid(pen, laid.food, laid.eaten, laid.bare, laid.fine, lines);
    }

    static void clear(Pen pen, Laid laid) {
        MealScene.clear(pen, laid.food, laid.fine);
    }

    static Portion food(ItemStack stack, Serving serving) {
        // The list is read four times a second, a full server would ask for it some hundred times per frame
        long time = System.nanoTime() / 250_000_000L;
        if (time != looked) {
            looked = time;
            Object now = Minecraft.getInstance().getResourceManager().listPacks().map(pack -> pack.packId()).toList();
            if (!now.equals(packs)) {
                packs = now;
                FOODS.clear();
                Portion.forget();
            }
        }
        String path = UseLook.path(stack);
        // The oven shows something that is held as if it lay on a plate
        return FOODS.computeIfAbsent(serving + " " + UseLook.namespace(stack) + ":" + path, name -> {
            Dish dish = UseLook.namespace(stack).equals(Chloris.ID) ? Dish.of(path) : null;
            int[] known = EatingEngine.colors(stack);
            int[] picture = HandScene.picture(UseLook.namespace(stack), path);
            int[] colors = known;
            if (picture != null && !(serving != null && serving.drink())) {
                colors = Tone.colors(picture, serving != null && serving.deep() ? HandScene.picture("minecraft", "bowl") : null, known);
            }
            return new Portion(name, path, dish, serving, picture, colors);
        });
    }
}
