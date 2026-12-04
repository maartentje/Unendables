package be.maarten.unendables;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class ItemConfig {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();
    public static final ModConfigSpec.IntValue BONE_MEAL_COOLDOWN = BUILDER
            .comment("Cooldown after a successful Unending Bone Meal application, in ticks. 0 disables the cooldown.")
            .translation("unendables.configuration.bone_meal.cooldown")
            .defineInRange("unendingBoneMealCooldownTicks", 10, 0, 1200000);
    public static final ModConfigSpec.IntValue SWIFTNESS_LEVEL = BUILDER.comment("Swiftness Module effect level.")
            .translation("unendables.configuration.module.effect_level").defineInRange("swiftnessModuleEffectLevel", 2, 1, 5);
    public static final ModConfigSpec.IntValue JUMPING_LEVEL = BUILDER.comment("Jumping Module effect level.")
            .translation("unendables.configuration.module.effect_level").defineInRange("jumpingModuleEffectLevel", 2, 1, 5);
    public static final ModConfigSpec.IntValue RESISTANCE_LEVEL = BUILDER.comment("Resistance Module effect level.")
            .translation("unendables.configuration.resistance.level").defineInRange("resistanceModuleEffectLevel", 3, 1, 4);
    public static final ModConfigSpec.IntValue TOTEM_COOLDOWN = BUILDER.comment("Totem Module cooldown in seconds.")
            .translation("unendables.configuration.totem.cooldown").defineInRange("totemModuleCooldownSeconds", 60, 1, 3600);
    public static final ModConfigSpec.DoubleValue JETPACK_ASCENT = BUILDER.comment("Maximum upward Jetpack velocity in blocks per tick.")
            .translation("unendables.configuration.jetpack.ascent").defineInRange("jetpackModuleAscentSpeed", 0.30, 0.05, 1.00);
    public static final ModConfigSpec.DoubleValue JETPACK_HORIZONTAL = BUILDER.comment("Maximum horizontal Jetpack velocity in blocks per tick while applying thrust.")
            .translation("unendables.configuration.jetpack.horizontal").defineInRange("jetpackModuleHorizontalSpeed", 0.15, 0.05, 0.50);
    public static final ModConfigSpec.IntValue MAGNETISM_RADIUS = BUILDER.comment("Magnetism Module attraction radius in blocks.")
            .translation("unendables.configuration.magnetism.radius").defineInRange("magnetismModuleRadius", 6, 1, 32);
    public static final ModConfigSpec.BooleanValue MAGNETISM_ITEMS = BUILDER.comment("Attract dropped items.")
            .translation("unendables.configuration.magnetism.items").define("magnetismModuleAttractItems", true);
    public static final ModConfigSpec.BooleanValue MAGNETISM_EXPERIENCE = BUILDER.comment("Attract experience orbs.")
            .translation("unendables.configuration.magnetism.experience").define("magnetismModuleAttractExperience", true);
    public static final ModConfigSpec.BooleanValue TRACKING_ENEMIES = BUILDER.translation("unendables.configuration.tracking.enemies").define("trackingModuleEnemies", true);
    public static final ModConfigSpec.IntValue TRACKING_RADIUS = BUILDER.translation("unendables.configuration.tracking.radius").defineInRange("trackingModuleRadius", 12, 1, 32);
    public static final ModConfigSpec.BooleanValue TRACKING_TARGETS = BUILDER.translation("unendables.configuration.tracking.targets").define("trackingModuleTargets", true);
    public static final ModConfigSpec.IntValue TRACKING_DURATION = BUILDER.translation("unendables.configuration.tracking.duration").defineInRange("trackingModuleDurationSeconds", 10, 1, 60);
    public static final ModConfigSpec.IntValue TRACKING_DISTANCE = BUILDER.translation("unendables.configuration.tracking.distance").defineInRange("trackingModuleDistance", 32, 1, 64);
    public static final ModConfigSpec.BooleanValue TRACKING_PLAYERS = BUILDER.translation("unendables.configuration.tracking.players").define("trackingModulePlayers", false);
    public static final ModConfigSpec.DoubleValue STEP_ASSIST_HEIGHT = BUILDER.comment("Minimum effective step height in blocks.")
            .translation("unendables.configuration.step_assist.height").defineInRange("stepAssistModuleHeight", 1.0, 0.6, 2.0);
    public static final ModConfigSpec.BooleanValue STEP_ASSIST_SNEAK = BUILDER.comment("Disable step assistance while sneaking.")
            .translation("unendables.configuration.step_assist.sneak").define("stepAssistModuleDisableWhileSneaking", true);
    public static final ModConfigSpec.DoubleValue REACH_BLOCK = BUILDER.comment("Additional block interaction range in blocks; 0 disables the bonus.")
            .translation("unendables.configuration.reach.block").defineInRange("reachModuleBlockReach", 1.5, 0.0, 5.0);
    public static final ModConfigSpec.DoubleValue REACH_ENTITY = BUILDER.comment("Additional entity interaction range in blocks; 0 disables the bonus.")
            .translation("unendables.configuration.reach.entity").defineInRange("reachModuleEntityReach", 1.0, 0.0, 5.0);
    public static final ModConfigSpec.IntValue CHARGING_OUTPUT = BUILDER.comment("Maximum energy supplied to carried items per tick, in FE/t.")
            .translation("unendables.configuration.charging.output").defineInRange("chargingModuleEnergyOutput", 500, 1, 100000);
    public static final ModConfigSpec SPEC = BUILDER.build();

    private ItemConfig() {}

    public static int boneMealCooldown() { return SPEC.isLoaded() ? BONE_MEAL_COOLDOWN.getAsInt() : 10; }
    public static int swiftnessLevel() { return SPEC.isLoaded() ? SWIFTNESS_LEVEL.getAsInt() : 2; }
    public static int jumpingLevel() { return SPEC.isLoaded() ? JUMPING_LEVEL.getAsInt() : 2; }
    public static int resistanceLevel() { return SPEC.isLoaded() ? RESISTANCE_LEVEL.getAsInt() : 3; }
    public static int totemCooldown() { return SPEC.isLoaded() ? TOTEM_COOLDOWN.getAsInt() : 60; }
    public static double jetpackAscent() { return SPEC.isLoaded() ? JETPACK_ASCENT.getAsDouble() : 0.30; }
    public static double jetpackHorizontal() { return SPEC.isLoaded() ? JETPACK_HORIZONTAL.getAsDouble() : 0.15; }
    public static int magnetismRadius() { return SPEC.isLoaded() ? MAGNETISM_RADIUS.getAsInt() : 6; }
    public static boolean magnetismItems() { return !SPEC.isLoaded() || MAGNETISM_ITEMS.getAsBoolean(); }
    public static boolean magnetismExperience() { return !SPEC.isLoaded() || MAGNETISM_EXPERIENCE.getAsBoolean(); }
    public static boolean trackingEnemies() { return !SPEC.isLoaded() || TRACKING_ENEMIES.getAsBoolean(); }
    public static int trackingRadius() { return SPEC.isLoaded() ? TRACKING_RADIUS.getAsInt() : 12; }
    public static boolean trackingTargets() { return !SPEC.isLoaded() || TRACKING_TARGETS.getAsBoolean(); }
    public static int trackingDuration() { return SPEC.isLoaded() ? TRACKING_DURATION.getAsInt() : 10; }
    public static int trackingDistance() { return SPEC.isLoaded() ? TRACKING_DISTANCE.getAsInt() : 32; }
    public static boolean trackingPlayers() { return SPEC.isLoaded() && TRACKING_PLAYERS.getAsBoolean(); }
    public static double stepAssistHeight() { return SPEC.isLoaded() ? STEP_ASSIST_HEIGHT.getAsDouble() : 1.0; }
    public static boolean stepAssistDisableSneaking() { return !SPEC.isLoaded() || STEP_ASSIST_SNEAK.getAsBoolean(); }
    public static double reachBlock() { return SPEC.isLoaded() ? REACH_BLOCK.getAsDouble() : 1.5; }
    public static double reachEntity() { return SPEC.isLoaded() ? REACH_ENTITY.getAsDouble() : 1.0; }
    public static int chargingOutput() { return SPEC.isLoaded() ? CHARGING_OUTPUT.getAsInt() : 500; }
}
