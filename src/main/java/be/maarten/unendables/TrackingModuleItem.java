package be.maarten.unendables;

public class TrackingModuleItem extends ModuleItem {
    public TrackingModuleItem(Properties properties) { super(properties, "tooltip.unendables.tracking.effect", "tooltip.unendables.tracking.both"); }
    @Override protected String descriptionKey() {
        if (ItemConfig.trackingEnemies()) return ItemConfig.trackingTargets() ? "tooltip.unendables.tracking.both" : "tooltip.unendables.tracking.enemies";
        return ItemConfig.trackingTargets() ? "tooltip.unendables.tracking.targets" : "tooltip.unendables.tracking.neither";
    }
}
