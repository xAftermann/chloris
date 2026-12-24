/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * Everything that comes out of the kitchen, one line each.
 * In: nothing. Out: food values, effects, colors and the way it is eaten.
 * INVARIANT: tools/generate_chloris_assets.py reads the lines of this table, keep one dish per line.
 * INVARIANT: no dish feeds better than the best food of the game (rabbit stew 10, golden carrot 1.2 per point) by more than two points.
 */
package woldan.chloris.core;

public enum Dish {
    // Petals, eaten raw or cooked with
    LAVENDER_PETALS("lavender_petals", BiteStyle.JUICY_FRUIT, 1, 0.1F, Vessel.NONE, null, 0, false, 0xA985E0, 0xD8C2FA),
    ROSE_PETALS("rose_petals", BiteStyle.JUICY_FRUIT, 1, 0.1F, Vessel.NONE, null, 0, false, 0xE0506E, 0xFFB4C0),
    VIOLET_PETALS("violet_petals", BiteStyle.JUICY_FRUIT, 1, 0.1F, Vessel.NONE, null, 0, false, 0x7A4CC8, 0xC2A0F0),

    // Hot teas and infusions
    LAVENDER_CALMING_TEA("lavender_calming_tea", BiteStyle.HOT_DRINK_TEA, 2, 0.3F, Vessel.CUP, Comfort.SOOTHING_CALM, 120, true, 0xA98AD8, 0xE8D8FF),
    HIBISCUS_RUBY_TEA("hibiscus_ruby_tea", BiteStyle.HOT_DRINK_TEA, 2, 0.3F, Vessel.CUP, Comfort.COOLING_COMFORT, 90, true, 0xC81E46, 0xFF8098),
    CHAMOMILE_HONEY_TEA("chamomile_honey_tea", BiteStyle.HOT_DRINK_TEA, 4, 0.4F, Vessel.CUP, Comfort.SOOTHING_CALM, 150, true, 0xE8B030, 0xFFF0B0),
    JASMINE_GREEN_TEA("jasmine_green_tea", BiteStyle.HOT_DRINK_TEA, 2, 0.3F, Vessel.CUP, Comfort.GREEN_THUMB, 120, true, 0xA8C04A, 0xF0F4C0),
    CINDER_SPICE_CHAI("cinder_spice_chai", BiteStyle.HOT_DRINK_TEA, 4, 0.4F, Vessel.CUP, Comfort.WARMING_COMFORT, 240, true, 0xB8602C, 0xF8C080),
    MOONBLOOM_NIGHT_ELIXIR("moonbloom_night_elixir", BiteStyle.HOT_DRINK_TEA, 3, 0.6F, Vessel.BOTTLE, Comfort.SOOTHING_CALM, 300, true, 0x7AA8E8, 0xE0F4FF),
    STARLIGHT_DEW_TONIC("starlight_dew_tonic", BiteStyle.HOT_DRINK_TEA, 4, 0.8F, Vessel.BOTTLE, Comfort.BOTANICAL_VITALITY, 60, false, 0xF0E0A0, 0xFFFFFF),
    BERRY_SMOOTHIE("berry_smoothie", BiteStyle.HOT_DRINK_TEA, 5, 0.5F, Vessel.BOTTLE, Comfort.BOTANICAL_VITALITY, 15, false, 0xA8408C, 0xF0A8D0),
    STARFRUIT_COOLER("starfruit_cooler", BiteStyle.HOT_DRINK_TEA, 4, 0.5F, Vessel.BOTTLE, Comfort.COOLING_COMFORT, 180, false, 0xF0D048, 0xFFF8C0),

    // Pastries, sweets and jams
    STRAWBERRY_CREAM_TART("strawberry_cream_tart", BiteStyle.CRUNCHY_SOLID, 7, 0.6F, Vessel.NONE, null, 0, false, 0xE8384C, 0xFFF4E0),
    BLUEBERRY_PANCAKE_STACK("blueberry_pancake_stack", BiteStyle.SOFT_PASTRY, 9, 0.6F, Vessel.NONE, null, 0, false, 0xD89448, 0x5060C8),
    ROSE_PETAL_JAM_TOAST("rose_petal_jam_toast", BiteStyle.CRUNCHY_SOLID, 7, 0.6F, Vessel.NONE, null, 0, false, 0xD8A058, 0xD83A5C),
    CANDIED_VIOLETS("candied_violets", BiteStyle.CRUNCHY_SOLID, 3, 0.4F, Vessel.NONE, Comfort.SOOTHING_CALM, 30, false, 0x8A5CD8, 0xF0E8FF),
    FLORAL_MACARON_BOX("floral_macaron_box", BiteStyle.SOFT_PASTRY, 6, 0.6F, Vessel.NONE, Comfort.SOOTHING_CALM, 45, false, 0xF0A0BC, 0xB8D890),
    VANILLA_BEAN_BRIOCHE("vanilla_bean_brioche", BiteStyle.SOFT_PASTRY, 7, 0.7F, Vessel.NONE, null, 0, false, 0xD88C3C, 0xFCE8B0),
    HONEYED_FIG_CAKE("honeyed_fig_cake", BiteStyle.SOFT_PASTRY, 9, 0.7F, Vessel.NONE, null, 0, false, 0xC07838, 0x8A3C68),
    SUN_TOMATO_BRUSCHETTA("sun_tomato_bruschetta", BiteStyle.CRUNCHY_SOLID, 7, 0.7F, Vessel.NONE, Comfort.GREEN_THUMB, 45, false, 0xE07028, 0xD8A860),
    DRAGONFRUIT_SORBET("dragonfruit_sorbet", BiteStyle.SOFT_PASTRY, 6, 0.5F, Vessel.BOWL, Comfort.COOLING_COMFORT, 120, false, 0xF060A8, 0xFFE0F0),
    STARFRUIT_TARTLET("starfruit_tartlet", BiteStyle.CRUNCHY_SOLID, 7, 0.6F, Vessel.NONE, null, 0, false, 0xF4CC34, 0xD89850),
    BLACKBERRY_CRUMBLE("blackberry_crumble", BiteStyle.SOFT_PASTRY, 8, 0.6F, Vessel.NONE, null, 0, false, 0x5A2468, 0xD8A868),
    VANILLA_CUSTARD("vanilla_custard", BiteStyle.SOFT_PASTRY, 6, 0.7F, Vessel.BOWL, null, 0, false, 0xF8E088, 0xB87830),
    HONEY_GLAZED_FIGS("honey_glazed_figs", BiteStyle.JUICY_FRUIT, 7, 0.6F, Vessel.NONE, null, 0, false, 0x8A3C68, 0xF0A830),
    VIOLET_SHORTBREAD("violet_shortbread", BiteStyle.CRUNCHY_SOLID, 5, 0.5F, Vessel.NONE, null, 0, false, 0xE8C888, 0x8A5CD0),

    // Hearty dishes and bowls
    LOTUS_TRUFFLE_SOUP("lotus_truffle_soup", BiteStyle.SOUP_BOWL, 11, 0.9F, Vessel.BOWL, Comfort.BOTANICAL_VITALITY, 30, true, 0xB88C5C, 0xF0DCB8),
    BOTANICAL_GARDEN_SALAD("botanical_garden_salad", BiteStyle.SOUP_BOWL, 8, 0.7F, Vessel.BOWL, Comfort.GREEN_THUMB, 120, false, 0x6CB040, 0xF08A3C),
    WILD_HERB_STEW("wild_herb_stew", BiteStyle.SOUP_BOWL, 10, 0.8F, Vessel.BOWL, Comfort.WARMING_COMFORT, 180, true, 0xA0703C, 0x70A048),
    SUN_TOMATO_SOUP("sun_tomato_soup", BiteStyle.SOUP_BOWL, 8, 0.7F, Vessel.BOWL, Comfort.WARMING_COMFORT, 120, true, 0xE86420, 0xFFD070),
    NECTAR_GLAZED_ROAST("nectar_glazed_roast", BiteStyle.CRUNCHY_SOLID, 12, 0.9F, Vessel.NONE, Comfort.BOTANICAL_VITALITY, 20, false, 0xA0502C, 0xF0A040),
    STUFFED_FIG_PLATTER("stuffed_fig_platter", BiteStyle.JUICY_FRUIT, 10, 0.7F, Vessel.BOWL, Comfort.BOTANICAL_VITALITY, 20, false, 0x7A3A6E, 0xF4E0C0),
    LOTUS_ROOT_CHIPS("lotus_root_chips", BiteStyle.CRUNCHY_SOLID, 5, 0.6F, Vessel.NONE, null, 0, false, 0xF0D090, 0xC08848),
    TRUFFLE_TOAST("truffle_toast", BiteStyle.CRUNCHY_SOLID, 8, 0.8F, Vessel.NONE, null, 0, false, 0xD8A058, 0x5A3C30),

    // The Turkish kitchen
    LENTIL_SOUP("lentil_soup", BiteStyle.SOUP_BOWL, 9, 0.8F, Vessel.BOWL, Comfort.WARMING_COMFORT, 180, true, 0xE0902C, 0xC8341E),
    MENEMEN("menemen", BiteStyle.SOUP_BOWL, 9, 0.8F, Vessel.BOWL, Comfort.BOTANICAL_VITALITY, 20, true, 0xE85A2C, 0xF8CC40),
    MANTI("manti", BiteStyle.SOUP_BOWL, 11, 0.8F, Vessel.BOWL, Comfort.WARMING_COMFORT, 120, true, 0xFAF5EA, 0xD8481E),
    BULGUR_PILAF("bulgur_pilaf", BiteStyle.SOUP_BOWL, 9, 0.8F, Vessel.BOWL, null, 0, true, 0xD8A850, 0xF0D490),
    STUFFED_PEPPERS("stuffed_peppers", BiteStyle.SOFT_PASTRY, 9, 0.8F, Vessel.NONE, Comfort.GREEN_THUMB, 90, false, 0x5E9A34, 0xF2E2BC),
    LAHMACUN("lahmacun", BiteStyle.CRUNCHY_SOLID, 9, 0.8F, Vessel.NONE, null, 0, false, 0xE0B070, 0xB8482A),
    SIMIT("simit", BiteStyle.CRUNCHY_SOLID, 6, 0.6F, Vessel.NONE, null, 0, false, 0xC07830, 0xF4DEA8),
    BAKLAVA("baklava", BiteStyle.SOFT_PASTRY, 6, 0.6F, Vessel.NONE, Comfort.BOTANICAL_VITALITY, 15, false, 0xE0A03C, 0x7CA83A),
    KUNEFE("kunefe", BiteStyle.SOFT_PASTRY, 9, 0.7F, Vessel.NONE, Comfort.WARMING_COMFORT, 60, false, 0xE88A2C, 0xFFF4DC),
    TURKISH_TEA("turkish_tea", BiteStyle.HOT_DRINK_TEA, 3, 0.4F, Vessel.GLASS, Comfort.WARMING_COMFORT, 120, true, 0xB8380F, 0xF08A3C),
    TURKISH_COFFEE("turkish_coffee", BiteStyle.HOT_DRINK_TEA, 3, 0.4F, Vessel.CUP, Comfort.BOTANICAL_VITALITY, 40, true, 0x4A2A18, 0xB88A5C),
    AYRAN("ayran", BiteStyle.HOT_DRINK_TEA, 4, 0.5F, Vessel.BOTTLE, Comfort.COOLING_COMFORT, 120, false, 0xF6F5F0, 0xFFFFFF);

    /** What is left in the hand afterwards. */
    public enum Vessel {
        NONE, CUP, GLASS, BOTTLE, BOWL
    }

    public final String path;
    public final BiteStyle style;
    public final int nutrition;
    public final float saturation;
    public final Vessel vessel;
    /** Null for none. */
    public final Comfort comfort;
    public final int seconds;
    /** Steam rises from it, also while it is only held. */
    public final boolean hot;
    /** Colors of crumbs, drops and steam. */
    public final int main;
    public final int second;

    Dish(String path, BiteStyle style, int nutrition, float saturation, Vessel vessel, Comfort comfort, int seconds, boolean hot,
            int main, int second) {
        this.path = path;
        this.style = style;
        this.nutrition = nutrition;
        this.saturation = saturation;
        this.vessel = vessel;
        this.comfort = comfort;
        this.seconds = seconds;
        this.hot = hot;
        this.main = main;
        this.second = second;
    }

    public boolean drink() {
        return style == BiteStyle.HOT_DRINK_TEA;
    }

    /** Petals are an ingredient and no dish of their own. */
    public boolean petals() {
        return ordinal() <= VIOLET_PETALS.ordinal();
    }

    /** The dish with this path, null for everything else. */
    public static Dish of(String path) {
        for (Dish dish : values()) {
            if (dish.path.equals(path)) {
                return dish;
            }
        }
        return null;
    }
}
