package be.maarten.unendables;

public class MagnetismModuleItem extends ModuleItem {
    public MagnetismModuleItem(Properties properties) {
        super(properties, "tooltip.unendables.magnetism.effect", "tooltip.unendables.magnetism.both");
    }

    @Override protected String descriptionKey() {
        if (ItemConfig.magnetismItems()) return ItemConfig.magnetismExperience()
                ? "tooltip.unendables.magnetism.both" : "tooltip.unendables.magnetism.items";
        return ItemConfig.magnetismExperience() ? "tooltip.unendables.magnetism.experience" : "tooltip.unendables.magnetism.neither";
    }
}
