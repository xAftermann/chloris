/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * Everything in common that is written differently from one version of the game to the next.
 * In: plain names and keys. Out: objects of the version that runs.
 * INVARIANT: apart from mixins only the classes in this package hold version lines (//?).
 * INVARIANT: the live lines are the ones for Minecraft 1.21.11, tools/buildmod.py --check makes sure of it.
 * Since 1.21.2 items and blocks must know their own key before they are built, so properties are always made here.
 */
package woldan.chloris.platform;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.registries.BuiltInRegistries;
//? if >=1.21.11
import net.minecraft.resources.Identifier;
//? else
//~ import net.minecraft.resources.ResourceLocation;
//? end
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.TagKey;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
//? if >=1.20.5
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.alchemy.PotionContents;
//? else
//~ import net.minecraft.world.item.alchemy.PotionUtils;
//? end
import net.minecraft.world.item.alchemy.Potions;
//? if >=1.21.2
import net.minecraft.world.item.component.Consumables;
//? end
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.Vec3;
import woldan.chloris.Chloris;

public final class ChlorisVersionBridge {
    private ChlorisVersionBridge() {
    }

    /** The key of an entry of Chloris in one of the registries of the game. */
    public static <T> ResourceKey<T> key(ResourceKey<? extends Registry<T>> registry, String path) {
        //? if >=1.21.11
        return ResourceKey.create(registry, Identifier.fromNamespaceAndPath(Chloris.ID, path));
        //? elif >=1.21
        //~ return ResourceKey.create(registry, ResourceLocation.fromNamespaceAndPath(Chloris.ID, path));
        //? else
        //~ return ResourceKey.create(registry, new ResourceLocation(Chloris.ID, path));
        //? end
    }

    /** The path of a key, without the name of the mod. */
    public static String path(ResourceKey<?> key) {
        //? if >=1.21.11
        return key.identifier().getPath();
        //? else
        //~ return key.location().getPath();
        //? end
    }

    /** The registry behind a key. */
    @SuppressWarnings("unchecked")
    public static <T> Registry<T> registry(ResourceKey<? extends Registry<T>> key) {
        Registry<Registry<?>> all = (Registry<Registry<?>>) BuiltInRegistries.REGISTRY;
        //? if >=1.21.2
        Registry<?> found = all.getValue((ResourceKey<Registry<?>>) (ResourceKey<?>) key);
        //? else
        //~ Registry<?> found = all.get((ResourceKey<Registry<?>>) (ResourceKey<?>) key);
        //? end
        if (found == null) {
            throw new IllegalArgumentException("No such registry: " + key);
        }
        return (Registry<T>) found;
    }

    public static Item.Properties item(ResourceKey<Item> key) {
        //? if >=1.21.2
        return new Item.Properties().setId(key);
        //? else
        //~ return new Item.Properties();
        //? end
    }

    /** Properties for the item of a block, which carries the name of the block. */
    public static Item.Properties blockItem(ResourceKey<Item> key) {
        //? if >=1.21.2
        return item(key).useBlockDescriptionPrefix();
        //? else
        //~ return item(key);
        //? end
    }

    public static BlockBehaviour.Properties block(ResourceKey<Block> key, BlockBehaviour.Properties properties) {
        //? if >=1.21.2
        return properties.setId(key);
        //? else
        //~ return properties;
        //? end
    }

    public static <T> TagKey<T> tag(ResourceKey<? extends Registry<T>> registry, String path) {
        //? if >=1.21.11
        return TagKey.create(registry, Identifier.fromNamespaceAndPath(Chloris.ID, path));
        //? elif >=1.21
        //~ return TagKey.create(registry, ResourceLocation.fromNamespaceAndPath(Chloris.ID, path));
        //? else
        //~ return TagKey.create(registry, new ResourceLocation(Chloris.ID, path));
        //? end
    }

    public static SoundEvent sound(ResourceKey<SoundEvent> key) {
        //? if >=1.21.11
        return SoundEvent.createVariableRangeEvent(key.identifier());
        //? else
        //~ return SoundEvent.createVariableRangeEvent(key.location());
        //? end
    }

    /** A grain of colored dust, for pollen and dew. */
    public static ParticleOptions dust(int color, float size) {
        //? if >=1.21.2
        return new DustParticleOptions(color, size);
        //? else
        //~ return new DustParticleOptions(new org.joml.Vector3f((color >> 16 & 255) / 255.0F, (color >> 8 & 255) / 255.0F,
        //~         (color & 255) / 255.0F), size);
        //? end
    }

    /** Finishes an entity type. Since 1.21.2 it has to know its own key too. */
    public static EntityType<?> entity(ResourceKey<EntityType<?>> key, EntityType.Builder<?> builder) {
        //? if >=1.21.2
        return builder.build(key);
        //? else
        //~ return builder.build(key.location().toString());
        //? end
    }

    /** True if the block at this place is a full one that nothing can be seen through. */
    public static boolean covers(Level level, BlockPos pos) {
        //? if >=1.21.2
        return level.getBlockState(pos).isSolidRender();
        //? else
        //~ return level.getBlockState(pos).isSolidRender(level, pos);
        //? end
    }

    /** What all small plants have in common. */
    public static BlockBehaviour.Properties plant() {
        BlockBehaviour.Properties properties = BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).instabreak()
                .sound(SoundType.GRASS).pushReaction(PushReaction.DESTROY);
        //? if >=1.21.9
        return properties.noCollision();
        //? else
        //~ return properties.noCollission();
        //? end
    }

    /** Food that may be a drink, which goes down also without hunger. */
    public static Item.Properties food(Item.Properties properties, int nutrition, float saturation, boolean drink) {
        if (!drink) {
            return food(properties, nutrition, saturation);
        }
        //? if >=1.21.2
        return properties.food(new FoodProperties.Builder().nutrition(nutrition).saturationModifier(saturation).alwaysEdible().build(),
                Consumables.defaultDrink().build());
        //? elif >=1.20.5
        //~ return properties.food(new FoodProperties.Builder().nutrition(nutrition).saturationModifier(saturation).alwaysEdible().build());
        //? else
        //~ return properties.food(new FoodProperties.Builder().nutrition(nutrition).saturationMod(saturation).alwaysEat().build());
        //? end
    }

    public static MobEffectInstance effect(MobEffect effect, int ticks) {
        //? if >=1.20.5
        return new MobEffectInstance(BuiltInRegistries.MOB_EFFECT.wrapAsHolder(effect), ticks);
        //? else
        //~ return new MobEffectInstance(effect, ticks);
        //? end
    }

    public static boolean has(LivingEntity entity, MobEffect effect) {
        //? if >=1.20.5
        return entity.hasEffect(BuiltInRegistries.MOB_EFFECT.wrapAsHolder(effect));
        //? else
        //~ return entity.hasEffect(effect);
        //? end
    }

    public static ItemStack waterBottle() {
        //? if >=1.20.5
        return PotionContents.createItemStack(Items.POTION, Potions.WATER);
        //? else
        //~ return PotionUtils.setPotion(new ItemStack(Items.POTION), Potions.WATER);
        //? end
    }

    public static boolean isWaterBottle(ItemStack stack) {
        //? if >=1.20.5
        return stack.is(Items.POTION) && stack.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY).is(Potions.WATER);
        //? else
        //~ return stack.is(Items.POTION) && PotionUtils.getPotion(stack) == Potions.WATER;
        //? end
    }

    /** Takes nausea and darkness away. */
    public static void clearHead(LivingEntity entity) {
        //? if >=1.21.5
        entity.removeEffect(MobEffects.NAUSEA);
        //? else
        //~ entity.removeEffect(MobEffects.CONFUSION);
        //? end
        entity.removeEffect(MobEffects.DARKNESS);
    }

    public static Item.Properties food(Item.Properties properties, int nutrition, float saturation) {
        //? if >=1.20.5
        return properties.food(new FoodProperties.Builder().nutrition(nutrition).saturationModifier(saturation).build());
        //? else
        //~ return properties.food(new FoodProperties.Builder().nutrition(nutrition).saturationMod(saturation).build());
        //? end
    }

    /** False in the Nether, the End and other places without day and night. */
    public static boolean hasDays(Level level) {
        return level.dimensionType().hasSkyLight() && !level.dimensionType().hasFixedTime();
    }

    /** How far the picture of a plant is moved from the middle of its block. */
    public static Vec3 offset(BlockState state, BlockGetter level, BlockPos pos) {
        //? if >=1.21.2
        return state.getOffset(pos);
        //? else
        //~ return state.getOffset(level, pos);
        //? end
    }

    /** Whether something is eaten or drunk, whatever mod it comes from. */
    public static boolean eatable(ItemStack stack) {
        String use = stack.isEmpty() ? "" : stack.getUseAnimation().name();
        return use.equals("EAT") || use.equals("DRINK");
    }

    /** Whether a player can eat this now. Drinks without food value always fit. */
    public static boolean hungry(Player player, ItemStack stack) {
        //? if >=1.20.5
        var food = stack.get(net.minecraft.core.component.DataComponents.FOOD);
        return food == null || player.canEat(food.canAlwaysEat());
        //? else
        //~ var food = stack.getItem().getFoodProperties();
        //~ return food == null || player.canEat(food.canAlwaysEat());
        //? end
    }
}
