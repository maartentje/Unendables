package be.maarten.unendables;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.List;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.registries.DeferredItem;

public final class AvailabilityConfig {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();
    private static final Map<DeferredItem<? extends Item>, ModConfigSpec.BooleanValue> ITEMS = new LinkedHashMap<>();

    static {
        add("unending_core_one", Unendables.UNENDING_CORE_ONE);
        add("unending_core_two", Unendables.UNENDING_CORE_TWO);
        add("unending_core_three", Unendables.UNENDING_CORE_THREE);
        add("unending_core_four", Unendables.UNENDING_CORE_FOUR);
        add("unending_core_five", Unendables.UNENDING_CORE_FIVE);
        add("unending_iron_multitool", Unendables.UNENDING_IRON_MULTITOOL);
        add("unending_diamond_multitool", Unendables.UNENDING_DIAMOND_MULTITOOL);
        add("unending_netherite_multitool", Unendables.UNENDING_NETHERITE_MULTITOOL);
        add("unending_torch", Unendables.UNENDING_TORCH);
        add("unending_water_bucket", Unendables.UNENDING_WATER_BUCKET);
        add("unending_lava_bucket", Unendables.UNENDING_LAVA_BUCKET);
        add("unending_bone_meal", Unendables.UNENDING_BONE_MEAL);
        add("unending_ender_pearl", Unendables.UNENDING_ENDER_PEARL);
        add("unending_experience_bottle", Unendables.UNENDING_EXPERIENCE_BOTTLE);
        add("unending_bread", Unendables.UNENDING_BREAD);
        add("unending_golden_carrot", Unendables.UNENDING_GOLDEN_CARROT);
        add("unending_steak", Unendables.UNENDING_STEAK);
        add("module_controller", Unendables.MODULE_CONTROLLER);
        add("feeding_module", Unendables.FEEDING_MODULE);
        add("saturating_module", Unendables.SATURATING_MODULE);
        add("night_vision_module", Unendables.NIGHT_VISION_MODULE);
        add("water_breathing_module", Unendables.WATER_BREATHING_MODULE);
        add("antidote_module", Unendables.ANTIDOTE_MODULE);
        add("purification_module", Unendables.PURIFICATION_MODULE);
        add("fire_resistance_module", Unendables.FIRE_RESISTANCE_MODULE);
        add("lava_resistance_module", Unendables.LAVA_RESISTANCE_MODULE);
        add("swiftness_module", Unendables.SWIFTNESS_MODULE);
        add("resistance_module", Unendables.RESISTANCE_MODULE);
        add("instant_mining_module", Unendables.INSTANT_MINING_MODULE);
        add("totem_module", Unendables.TOTEM_MODULE);
        add("jumping_module", Unendables.JUMPING_MODULE);
        add("slow_falling_module", Unendables.SLOW_FALLING_MODULE);
        add("magnetism_module", Unendables.MAGNETISM_MODULE);
        add("tracking_module", Unendables.TRACKING_MODULE);
        add("step_assist_module", Unendables.STEP_ASSIST_MODULE);
        add("flight_module", Unendables.FLIGHT_MODULE);
        add("jetpack_module", Unendables.JETPACK_MODULE);
        add("reach_module", Unendables.REACH_MODULE);
        add("charging_module", Unendables.CHARGING_MODULE);
        add("invulnerability_module", Unendables.INVULNERABILITY_MODULE);
        add("proximity_energy_cell", Unendables.PROXIMITY_ENERGY_CELL_ITEM);
        add("unstable_energy_cell", Unendables.UNSTABLE_ENERGY_CELL_ITEM);
        add("stabilized_energy_cell", Unendables.STABILIZED_ENERGY_CELL_ITEM);
        add("perfected_energy_cell", Unendables.PERFECTED_ENERGY_CELL_ITEM);
        add("stabilized_replicator", Unendables.STABILIZED_REPLICATOR_ITEM);
        add("perfected_replicator", Unendables.PERFECTED_REPLICATOR_ITEM);
        add("perfected_fluid_replicator", Unendables.PERFECTED_FLUID_REPLICATOR_ITEM);
    }

    public static final ModConfigSpec SPEC = BUILDER.build();

    private AvailabilityConfig() {}

    private static void add(String id, DeferredItem<? extends Item> item) {
        ITEMS.put(item, BUILDER.comment("Whether this content is enabled. Rejoin the world after changing this setting.")
                .translation("item.unendables." + id).worldRestart().define(id, true));
    }

    public static boolean isEnabled(DeferredItem<? extends Item> item) {
        ModConfigSpec.BooleanValue value = ITEMS.get(item);
        return value == null || !SPEC.isLoaded() || value.getAsBoolean();
    }

    public static boolean isEnabled(Item item) {
        return ITEMS.entrySet().stream().filter(entry -> entry.getKey().get() == item)
                .findFirst().map(entry -> !SPEC.isLoaded() || entry.getValue().getAsBoolean()).orElse(true);
    }

    /** Checks a block's item setting; blocks without an item need their own availability check. */
    public static boolean isEnabled(Block block) {
        Item item = block.asItem();
        return item == Items.AIR || isEnabled(item);
    }

    /** Registered items whose availability is controlled by this configuration. */
    public static List<Item> configurableItems() {
        return ITEMS.keySet().stream().<Item>map(DeferredItem::get).toList();
    }
}
