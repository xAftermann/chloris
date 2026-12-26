/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * Shows the next step above the hotbar while somebody looks at a block of the kitchen or at a plant that has something to give.
 * In: the ticks of the client and the block in the middle of the screen. Out: one line, the same place where the game talks about beds.
 * INVARIANT: a look tells a step once and again when it changes. What somebody has read a few times in one session is not repeated.
 * INVARIANT: reads what the client knows anyway, nothing is asked from the server.
 */
package woldan.chloris.client;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import woldan.chloris.block.CezveBlock;
import woldan.chloris.block.DewBellBlock;
import woldan.chloris.block.FlytrapBlock;
import woldan.chloris.block.NepenthesBlock;
import woldan.chloris.block.PricklyPearBlock;
import woldan.chloris.block.SamovarBlock;
import woldan.chloris.block.SnapBloomBlock;
import woldan.chloris.block.SofraBlock;
import woldan.chloris.block.StoneOvenBlock;
import woldan.chloris.block.SundewBlock;
import woldan.chloris.core.ChlorisConfig;
import woldan.chloris.core.Flora;
import woldan.chloris.core.Guide;
import woldan.chloris.core.KitchenRules;
import woldan.chloris.entity.LaidTable;
import woldan.chloris.registry.ChlorisBlocks;

public final class KitchenHint {
    /** Ticks a look has to rest on a block, so that nothing flashes up while walking past. */
    private static final int STEADY = 8;
    /** So many times a step is told in one session. */
    private static final int KNOWN = 4;

    private static final Map<String, Integer> READ = new HashMap<>();
    private static BlockPos place;
    private static Guide.Line told;
    private static int steady;

    private KitchenHint() {
    }

    /** Called at the end of every client tick. */
    public static void tick(Minecraft game) {
        BlockPos at = game.player != null && game.level != null && game.screen == null && ChlorisConfig.Hints.STEPS.get()
                && game.hitResult instanceof BlockHitResult hit && hit.getType() == HitResult.Type.BLOCK ? hit.getBlockPos() : null;
        if (at == null || !at.equals(place)) {
            place = at;
            told = null;
            steady = 0;
            return;
        }
        if (++steady < STEADY) {
            return;
        }
        Guide.Line line = step(game.level, at, game.level.getBlockState(at));
        if (line == null || line.equals(told)) {
            return;
        }
        told = line;
        if (line.tone() != Guide.Tone.STEP || READ.merge(line.key(), 1, Integer::sum) <= KNOWN) {
            game.player.displayClientMessage(GuideLines.text(line), true);
        }
    }

    private static Guide.Line step(Level level, BlockPos pos, BlockState state) {
        if (state.getBlock() instanceof SamovarBlock) {
            return Guide.samovar(state.getValue(SamovarBlock.FILL));
        } else if (state.getBlock() instanceof CezveBlock) {
            return Guide.cezve(state.getValue(CezveBlock.FILL), CezveBlock.heated(level, pos));
        } else if (state.getBlock() instanceof SofraBlock) {
            LaidTable table = LaidTable.at(level, pos);
            return Guide.sofra(table != null && table.full(0, 1, 2, 3) >= 0);
        } else if (state.getBlock() instanceof StoneOvenBlock) {
            return oven(LaidTable.at(level, pos), state.getValue(BlockStateProperties.LIT));
        }
        Flora flora = ChlorisBlocks.flora(state.getBlock());
        return flora == null ? null : Guide.plant(flora, switch (flora.kind) {
            case FLYTRAP -> state.getValue(FlytrapBlock.DEW) ? 1 : 0;
            case SUNDEW -> state.getValue(SundewBlock.RESIN);
            case PITCHER -> state.getValue(NepenthesBlock.FLUID);
            case BELL -> state.getValue(DewBellBlock.WATER);
            case PRICKLY_PEAR -> state.getValue(PricklyPearBlock.FRUIT);
            case SNAP_BLOOM -> state.getValue(SnapBloomBlock.STAGE);
            default -> 0;
        });
    }

    private static Guide.Line oven(LaidTable table, boolean lit) {
        boolean raw = false;
        boolean done = false;
        for (int seat = 0; table != null && seat < KitchenRules.SEATS; seat++) {
            ItemStack stack = table.plate(seat);
            boolean bakes = !LaidTable.baked(stack).isEmpty();
            raw |= bakes;
            done |= !stack.isEmpty() && !bakes;
        }
        return Guide.oven(lit, raw, done);
    }
}
