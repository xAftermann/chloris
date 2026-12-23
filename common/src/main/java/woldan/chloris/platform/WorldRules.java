/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * The rules, enchantments and worn out tools of the game for the living part of Chloris.
 * In: a world or a stack. Out: plain numbers.
 * INVARIANT: server side only.
 */
package woldan.chloris.platform;

import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
//? if >=1.21.11
import net.minecraft.world.level.gamerules.GameRules;
//? else
//~ import net.minecraft.world.level.GameRules;
//? end
//? if <1.20.5
//~ import net.minecraft.world.InteractionHand;
//? end

public final class WorldRules {
    private WorldRules() {
    }

    public static int tickSpeed(ServerLevel level) {
        //? if >=1.21.11
        return level.getGameRules().get(GameRules.RANDOM_TICK_SPEED);
        //? else
        //~ return level.getGameRules().getInt(GameRules.RULE_RANDOMTICKING);
        //? end
    }

    public static boolean spawns(ServerLevel level) {
        //? if >=1.21.11
        return level.getGameRules().get(GameRules.SPAWN_MOBS);
        //? else
        //~ return level.getGameRules().getBoolean(GameRules.RULE_DOMOBSPAWNING);
        //? end
    }

    public static int fortune(ServerLevel level, ItemStack tool) {
        //? if >=1.21.2
        return EnchantmentHelper.getItemEnchantmentLevel(level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT)
                .getOrThrow(Enchantments.FORTUNE), tool);
        //? elif >=1.21
        //~ return EnchantmentHelper.getItemEnchantmentLevel(level.registryAccess().registryOrThrow(Registries.ENCHANTMENT)
        //~         .getHolderOrThrow(Enchantments.FORTUNE), tool);
        //? else
        //~ return EnchantmentHelper.getItemEnchantmentLevel(Enchantments.BLOCK_FORTUNE, tool);
        //? end
    }

    public static void wear(ItemStack tool, Player player, boolean mainHand) {
        //? if >=1.20.5
        tool.hurtAndBreak(1, player, mainHand ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
        //? else
        //~ tool.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(mainHand ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND));
        //? end
    }
}
