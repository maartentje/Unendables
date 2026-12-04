package be.maarten.unendables;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class EnergyConfig {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();
    public static final ModConfigSpec.IntValue OUTPUT = BUILDER.comment("Maximum output of the Proximity Energy Cell in FE per tick.")
            .translation("unendables.configuration.energy.output").defineInRange("proximityEnergyCellMaximumOutput", 10, 0, Integer.MAX_VALUE);
    public static final ModConfigSpec.IntValue RANGE = BUILDER.comment("Activation range in blocks on each axis.")
            .translation("unendables.configuration.energy.range").defineInRange("proximityEnergyCellActivationRange", 4, 0, 1024);
    public static final ModConfigSpec.IntValue INTERFERENCE_EFFECT = BUILDER.comment("Seconds between interference effects; 0 disables them.")
            .translation("unendables.configuration.energy.interference_effect").defineInRange("proximityEnergyCellInterferenceEffectInterval", 3, 0, 1000000);
    public static final ModConfigSpec.IntValue UNSTABLE_MIN = value("unstableMinimumOutput", "min_output", 0, 0, 1000000000);
    public static final ModConfigSpec.IntValue UNSTABLE_MAX = value("unstableMaximumOutput", "max_output", 100, 1, 1000000000);
    public static final ModConfigSpec.IntValue INTERVAL_MIN = value("unstableMinimumIntervalSeconds", "min_interval", 3, 1, 1000000);
    public static final ModConfigSpec.IntValue INTERVAL_MAX = value("unstableMaximumIntervalSeconds", "max_interval", 10, 1, 1000000);
    public static final ModConfigSpec.IntValue OVERHEAT_TIME = value("unstableOverheatSeconds", "overheat_time", 30, 1, 1000000);
    public static final ModConfigSpec.IntValue COOLDOWN = value("unstableCooldownSeconds", "cooldown", 60, 1, 1000000);
    public static final ModConfigSpec.IntValue OVERHEAT_EFFECT = BUILDER.comment("Seconds between overheating effects; 0 disables them.")
            .translation("unendables.configuration.unstable.overheat_effect").defineInRange("unstableOverheatEffectInterval", 3, 0, 1000000);
    public static final ModConfigSpec.IntValue STABILIZED_MIN = stabilizedValue("stabilizedMinimumOutput", "min_output", 250, 0, 1000000000);
    public static final ModConfigSpec.IntValue STABILIZED_MAX = stabilizedValue("stabilizedMaximumOutput", "max_output", 500, 1, 1000000000);
    public static final ModConfigSpec.IntValue STABILIZED_INTERVAL_MIN = stabilizedValue("stabilizedMinimumIntervalSeconds", "min_interval", 5, 1, 1000000);
    public static final ModConfigSpec.IntValue STABILIZED_INTERVAL_MAX = stabilizedValue("stabilizedMaximumIntervalSeconds", "max_interval", 15, 1, 1000000);
    public static final ModConfigSpec.IntValue STABILIZED_OVERHEAT_TIME = stabilizedValue("stabilizedOverheatSeconds", "overheat_time", 120, 1, 1000000);
    public static final ModConfigSpec.IntValue STABILIZED_COOLDOWN = stabilizedValue("stabilizedCooldownSeconds", "cooldown", 30, 1, 1000000);
    public static final ModConfigSpec.IntValue STABILIZED_OVERHEAT_EFFECT = BUILDER.comment("Seconds between overheating effects; 0 disables them.")
            .translation("unendables.configuration.unstable.overheat_effect").defineInRange("stabilizedOverheatEffectInterval", 3, 0, 1000000);
    public static final ModConfigSpec.IntValue PERFECTED_OUTPUT = BUILDER.comment("Energy output of the Perfected Energy Cell in FE per tick.")
            .translation("unendables.configuration.perfected.output").defineInRange("perfectedEnergyOutput", 2000, 0, Integer.MAX_VALUE);
    public static final ModConfigSpec.IntValue REPLICATOR_INTERVAL = BUILDER.comment("Ticks between generation and output attempts.")
            .translation("unendables.configuration.replicator.interval").defineInRange("replicatorGenerationIntervalTicks", 20, 1, 1200000);
    public static final ModConfigSpec.IntValue REPLICATOR_ITEMS = BUILDER.comment("Maximum items generated per cycle, limited by the replicated item\'s default stack size and available buffer space.")
            .translation("unendables.configuration.replicator.items").defineInRange("replicatorItemsPerCycle", 20, 1, 1000000);
    public static final ModConfigSpec.IntValue PERFECTED_REPLICATOR_INTERVAL = BUILDER.comment("Ticks between generation and output attempts.")
            .translation("unendables.configuration.replicator.interval").defineInRange("perfectedReplicatorGenerationIntervalTicks", 20, 1, 1200000);
    public static final ModConfigSpec.IntValue PERFECTED_REPLICATOR_ITEMS = BUILDER.comment("Maximum items generated per cycle, limited by the replicated item\'s default stack size and available buffer space.")
            .translation("unendables.configuration.replicator.items").defineInRange("perfectedReplicatorItemsPerCycle", 64, 1, 1000000);
    public static final ModConfigSpec.IntValue PERFECTED_FLUID_REPLICATOR_OUTPUT = BUILDER.comment("Fluid generated per tick by the Perfected Fluid Replicator, in mB/t.")
            .translation("unendables.configuration.fluid_replicator.output").defineInRange("perfectedFluidReplicatorOutput", 1000, 1, 100000);
    public static final ModConfigSpec.IntValue PERFECTED_FLUID_REPLICATOR_BUFFER = BUILDER.comment("Perfected Fluid Replicator output buffer capacity, in mB.")
            .translation("unendables.configuration.fluid_replicator.buffer").defineInRange("perfectedFluidReplicatorBufferCapacity", 16000, 1000, 1000000);
    public static final ModConfigSpec SPEC = BUILDER.build();

    private static ModConfigSpec.IntValue value(String key, String label, int defaultValue, int min, int max) {
        return BUILDER.comment("Minimum values above their corresponding maximum are treated as the maximum.")
                .translation("unendables.configuration.unstable." + label).defineInRange(key, defaultValue, min, max);
    }

    private static ModConfigSpec.IntValue stabilizedValue(String key, String label, int defaultValue, int min, int max) {
        return BUILDER.comment("Minimum values above their corresponding maximum are treated as the maximum.")
                .translation("unendables.configuration.unstable." + label).defineInRange(key, defaultValue, min, max);
    }

    private EnergyConfig() {}

    public static int output() { return SPEC.isLoaded() ? OUTPUT.getAsInt() : 10; }
    public static int range() { return SPEC.isLoaded() ? RANGE.getAsInt() : 4; }
    public static int unstableMax() { return SPEC.isLoaded() ? UNSTABLE_MAX.getAsInt() : 100; }
    public static int unstableMin() { return Math.min(unstableMax(), SPEC.isLoaded() ? UNSTABLE_MIN.getAsInt() : 0); }
    public static int intervalMax() { return SPEC.isLoaded() ? INTERVAL_MAX.getAsInt() : 10; }
    public static int intervalMin() { return Math.min(intervalMax(), SPEC.isLoaded() ? INTERVAL_MIN.getAsInt() : 3); }
    public static int overheatTime() { return SPEC.isLoaded() ? OVERHEAT_TIME.getAsInt() : 30; }
    public static int cooldown() { return SPEC.isLoaded() ? COOLDOWN.getAsInt() : 60; }
    public static int interferenceEffectInterval() { return SPEC.isLoaded() ? INTERFERENCE_EFFECT.getAsInt() : 3; }
    public static int overheatEffectInterval() { return SPEC.isLoaded() ? OVERHEAT_EFFECT.getAsInt() : 3; }
    public static int stabilizedMax() { return SPEC.isLoaded() ? STABILIZED_MAX.getAsInt() : 500; }
    public static int stabilizedMin() { return Math.min(stabilizedMax(), SPEC.isLoaded() ? STABILIZED_MIN.getAsInt() : 250); }
    public static int stabilizedIntervalMax() { return SPEC.isLoaded() ? STABILIZED_INTERVAL_MAX.getAsInt() : 15; }
    public static int stabilizedIntervalMin() { return Math.min(stabilizedIntervalMax(), SPEC.isLoaded() ? STABILIZED_INTERVAL_MIN.getAsInt() : 5); }
    public static int stabilizedOverheatTime() { return SPEC.isLoaded() ? STABILIZED_OVERHEAT_TIME.getAsInt() : 120; }
    public static int stabilizedCooldown() { return SPEC.isLoaded() ? STABILIZED_COOLDOWN.getAsInt() : 30; }
    public static int stabilizedOverheatEffectInterval() { return SPEC.isLoaded() ? STABILIZED_OVERHEAT_EFFECT.getAsInt() : 3; }
    public static int perfectedOutput() { return SPEC.isLoaded() ? PERFECTED_OUTPUT.getAsInt() : 2000; }
    public static int replicatorInterval(boolean perfected) { return SPEC.isLoaded() ? (perfected ? PERFECTED_REPLICATOR_INTERVAL : REPLICATOR_INTERVAL).getAsInt() : 20; }
    public static int replicatorItems(boolean perfected) { return SPEC.isLoaded() ? (perfected ? PERFECTED_REPLICATOR_ITEMS : REPLICATOR_ITEMS).getAsInt() : (perfected ? 64 : 20); }
    public static int fluidReplicatorOutput() { return SPEC.isLoaded() ? PERFECTED_FLUID_REPLICATOR_OUTPUT.getAsInt() : 1000; }
    public static int fluidReplicatorBufferCapacity() { return SPEC.isLoaded() ? PERFECTED_FLUID_REPLICATOR_BUFFER.getAsInt() : 16000; }
}
