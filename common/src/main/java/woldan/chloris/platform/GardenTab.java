/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * Ticks off entries of the advancement tab for things no trigger of the game can see, like a worm in the soil.
 * In: a player and the name of an entry in tools/guidedata.py. Out: the entry is done, a second time does nothing.
 * INVARIANT: such an entry has a criterion named done with the trigger minecraft:impossible.
 * INVARIANT: a data pack may take entries away, a missing one is no mistake.
 */
package woldan.chloris.platform;

//? if >=1.20.2
import net.minecraft.advancements.AdvancementHolder;
//? else
//~ import net.minecraft.advancements.Advancement;
//? end
//? if >=1.21.11
import net.minecraft.resources.Identifier;
//? else
//~ import net.minecraft.resources.ResourceLocation;
//? end
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import woldan.chloris.Chloris;

public final class GardenTab {
    private GardenTab() {
    }

    public static void done(Player player, String entry) {
        MinecraftServer server = player instanceof ServerPlayer ? player.level().getServer() : null;
        if (server == null) {
            return;
        }
        String path = "garden/" + entry;
        //? if >=1.21.11
        AdvancementHolder found = server.getAdvancements().get(Identifier.fromNamespaceAndPath(Chloris.ID, path));
        //? elif >=1.21
        //~ AdvancementHolder found = server.getAdvancements().get(ResourceLocation.fromNamespaceAndPath(Chloris.ID, path));
        //? elif >=1.20.2
        //~ AdvancementHolder found = server.getAdvancements().get(new ResourceLocation(Chloris.ID, path));
        //? else
        //~ Advancement found = server.getAdvancements().getAdvancement(new ResourceLocation(Chloris.ID, path));
        //? end
        if (found != null) {
            ((ServerPlayer) player).getAdvancements().award(found, "done");
        }
    }
}
