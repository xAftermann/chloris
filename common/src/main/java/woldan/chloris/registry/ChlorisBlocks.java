/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * Makes a block, its item and its pot for every line in core.Flora.
 * In: Flora. Out: entries in ChlorisRegistry, of() and pot() for the rest of the mod.
 * INVARIANT: a new plant is a line in Flora, this class only changes for a new kind of block.
 * INVARIANT: finish runs once after all registries are filled, pots and fire need the finished blocks.
 */
package woldan.chloris.registry;

import java.util.EnumMap;
import java.util.IdentityHashMap;
import java.util.Map;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DoubleHighBlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.PlaceOnWaterBlockItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FlowerPotBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import woldan.chloris.block.CattailBlock;
import woldan.chloris.block.CezveBlock;
import woldan.chloris.block.CurtainBlock;
import woldan.chloris.block.DewBellBlock;
import woldan.chloris.block.FlytrapBlock;
import woldan.chloris.block.HydrangeaBlock;
import woldan.chloris.block.InsectJarBlock;
import woldan.chloris.block.IvyBlock;
import woldan.chloris.block.LavenderBlock;
import woldan.chloris.block.LotusBlock;
import woldan.chloris.block.MimosaBlock;
import woldan.chloris.block.MoonbloomBlock;
import woldan.chloris.block.NepenthesBlock;
import woldan.chloris.block.PollenPuffBlock;
import woldan.chloris.block.PricklyPearBlock;
import woldan.chloris.block.SmallFlowerBlock;
import woldan.chloris.block.SamovarBlock;
import woldan.chloris.block.SnapBloomBlock;
import woldan.chloris.block.SofraBlock;
import woldan.chloris.block.StoneOvenBlock;
import woldan.chloris.block.SundewBlock;
import woldan.chloris.block.TallPlantBlock;
import woldan.chloris.core.Flora;
import woldan.chloris.platform.ChlorisPlatform;
import woldan.chloris.platform.ChlorisVersionBridge;

public final class ChlorisBlocks {
    private static final Map<Flora, ChlorisRegistry.Entry<Block>> PLANTS = new EnumMap<>(Flora.class);
    private static final Map<Flora, ChlorisRegistry.Entry<Block>> POTS = new EnumMap<>(Flora.class);

    /** Which plant a block is, filled after registration. */
    private static final Map<Block, Flora> NAMES = new IdentityHashMap<>();
    public static final ChlorisRegistry.Entry<Block> INSECT_JAR = ChlorisRegistry.block("insect_jar", () -> BlockBehaviour.Properties.of()
            .strength(0.3F).sound(SoundType.GLASS).noOcclusion().lightLevel(InsectJarBlock::light), InsectJarBlock::new);

    // The kitchen. Pistons leave it alone, what lies on it could not follow
    public static final ChlorisRegistry.Entry<Block> SOFRA = ChlorisRegistry.block("sofra", () -> BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_ORANGE).strength(1.0F).sound(SoundType.WOOD).noOcclusion().pushReaction(PushReaction.BLOCK), SofraBlock::new);
    public static final ChlorisRegistry.Entry<Block> STONE_OVEN = ChlorisRegistry.block("stone_oven", () -> BlockBehaviour.Properties.of()
            .mapColor(MapColor.STONE).strength(2.0F, 6.0F).sound(SoundType.STONE).noOcclusion().pushReaction(PushReaction.BLOCK)
            .lightLevel(StoneOvenBlock::light), StoneOvenBlock::new);
    public static final ChlorisRegistry.Entry<Block> SAMOVAR = ChlorisRegistry.block("samovar", () -> BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_ORANGE).strength(1.0F).sound(SoundType.COPPER).noOcclusion().pushReaction(PushReaction.BLOCK)
            .lightLevel(SamovarBlock::light), SamovarBlock::new);
    public static final ChlorisRegistry.Entry<Block> CEZVE = ChlorisRegistry.block("cezve", () -> BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_ORANGE).strength(0.4F).sound(SoundType.COPPER).noOcclusion().pushReaction(PushReaction.BLOCK), CezveBlock::new);

    private ChlorisBlocks() {
    }

    public static void add() {
        for (Flora flora : Flora.values()) {
            ChlorisRegistry.Entry<Block> block = ChlorisRegistry.block(flora.path, () -> properties(flora), p -> make(flora, p));
            PLANTS.put(flora, block);
            ChlorisRegistry.blockItem(block, switch (flora.kind) {
                case TALL, REED -> DoubleHighBlockItem::new;
                case LOTUS -> PlaceOnWaterBlockItem::new;
                default -> BlockItem::new;
            }, flora == Flora.CINDER_BLOOM ? Item.Properties::fireResistant : p -> p);
            if (flora.potted()) {
                int light = flora.kind == Flora.Kind.MOONBLOOM ? 0 : flora.light;
                POTS.put(flora, ChlorisRegistry.block("potted_" + flora.path, () -> BlockBehaviour.Properties.of().instabreak()
                        .noOcclusion().pushReaction(PushReaction.DESTROY).lightLevel(state -> light),
                        p -> new FlowerPotBlock(block.get(), p)));
            }
        }
    }

    public static Block of(Flora flora) {
        return PLANTS.get(flora).get();
    }

    /** The plant of a block, null for all other blocks and for pots. */
    public static Flora flora(Block block) {
        return NAMES.get(block);
    }

    /** The plant in a flower pot, null for plants that do not fit into one. */
    public static Block pot(Flora flora) {
        ChlorisRegistry.Entry<Block> pot = POTS.get(flora);
        return pot == null ? null : pot.get();
    }

    private static BlockBehaviour.Properties properties(Flora flora) {
        BlockBehaviour.Properties properties = ChlorisVersionBridge.plant();
        switch (flora.kind) {
            case FLOWER, STAGED, HYDRANGEA, MOONBLOOM, PUFF, TALL, REED -> properties.offsetType(BlockBehaviour.OffsetType.XZ);
            case LOTUS -> properties = BlockBehaviour.Properties.of().mapColor(MapColor.PLANT)
                    .instabreak().sound(SoundType.LILY_PAD).noOcclusion().pushReaction(PushReaction.DESTROY);
            default -> {
            }
        }
        switch (flora.kind) {
            case STAGED, HYDRANGEA, IVY, MOONBLOOM, PRICKLY_PEAR, FLYTRAP, PITCHER, SUNDEW, SNAP_BLOOM, MIMOSA, PUFF, BELL ->
                    properties.randomTicks();
            default -> {
            }
        }
        if (flora.light > 0) {
            // The bud of the moonbloom is dark
            properties.lightLevel(state -> lit(state) ? flora.light : 0).emissiveRendering((state, level, pos) -> lit(state));
        }
        return properties;
    }

    private static boolean lit(BlockState state) {
        return !state.hasProperty(BlockStateProperties.OPEN) || state.getValue(BlockStateProperties.OPEN);
    }

    private static Block make(Flora flora, BlockBehaviour.Properties properties) {
        return switch (flora.kind) {
            case FLOWER, CARPET -> new SmallFlowerBlock(flora, properties);
            case STAGED -> new LavenderBlock(flora, properties);
            case HYDRANGEA -> new HydrangeaBlock(flora, properties);
            case TALL -> new TallPlantBlock(flora, properties);
            case REED -> new CattailBlock(flora, properties);
            case LOTUS -> new LotusBlock(flora, properties);
            case CURTAIN -> new CurtainBlock(flora, properties);
            case IVY -> new IvyBlock(properties);
            case MOONBLOOM -> new MoonbloomBlock(flora, properties);
            case PRICKLY_PEAR -> new PricklyPearBlock(flora, properties);
            case FLYTRAP -> new FlytrapBlock(flora, properties);
            case PITCHER -> new NepenthesBlock(flora, properties);
            case SUNDEW -> new SundewBlock(flora, properties);
            case SNAP_BLOOM -> new SnapBloomBlock(flora, properties);
            case MIMOSA -> new MimosaBlock(flora, properties);
            case PUFF -> new PollenPuffBlock(flora, properties);
            case BELL -> new DewBellBlock(flora, properties);
        };
    }

    public static void finish(ChlorisPlatform platform) {
        PLANTS.forEach((flora, block) -> {
            NAMES.put(block.get(), flora);
            platform.compost(block.get().asItem(), 0.65F);
            if (flora != Flora.CINDER_BLOOM && flora.soil != Flora.Soil.WATER) {
                platform.burns(block.get(), flora.kind == Flora.Kind.IVY ? 15 : 60, 100);
            }
        });
        POTS.forEach((flora, pot) -> platform.pot(PLANTS.get(flora).key(), pot.get()));
    }
}
