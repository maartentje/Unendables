package be.maarten.unendables;

import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

@EventBusSubscriber(modid = Unendables.MODID)
public final class StepAssistEffects {
    private static final Identifier MODIFIER_ID = Identifier.fromNamespaceAndPath(Unendables.MODID, "step_assist");
    private static final int INVENTORY_CHECK_INTERVAL = 5;
    private static final double EPSILON = 1.0e-8;
    private static final Map<ServerPlayer, Boolean> ACTIVE = new WeakHashMap<>();

    private StepAssistEffects() {}

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Pre event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        AttributeInstance attribute = player.getAttribute(Attributes.STEP_HEIGHT);
        if (attribute == null) return;
        if (!player.isAlive() || player.isSpectator()) {
            ACTIVE.remove(player);
            attribute.removeModifier(MODIFIER_ID);
            return;
        }
        if (player.tickCount % INVENTORY_CHECK_INTERVAL == 0 || !ACTIVE.containsKey(player)) {
            ACTIVE.put(player, ActiveModules.collect(player).contains(Unendables.STEP_ASSIST_MODULE.get()));
        }
        if (!ACTIVE.get(player) || ItemConfig.stepAssistDisableSneaking() && player.isShiftKeyDown()) {
            attribute.removeModifier(MODIFIER_ID);
            return;
        }

        // Recreate vanilla's calculation without our modifier, including other mods' multipliers.
        double base = attribute.getBaseValue();
        double multipliedBase = 0;
        double multipliedTotal = 1;
        AttributeModifier current = attribute.getModifier(MODIFIER_ID);
        for (AttributeModifier modifier : attribute.getModifiers()) {
            if (modifier.is(MODIFIER_ID)) continue;
            switch (modifier.operation()) {
                case ADD_VALUE -> base += modifier.amount();
                case ADD_MULTIPLIED_BASE -> multipliedBase += modifier.amount();
                case ADD_MULTIPLIED_TOTAL -> multipliedTotal *= 1 + modifier.amount();
            }
        }
        double factor = (1 + multipliedBase) * multipliedTotal;
        double raw = base * factor;
        double original = attribute.getAttribute().value().sanitizeValue(raw);
        double target = ItemConfig.stepAssistHeight();
        if (original >= target || !Double.isFinite(factor) || factor <= EPSILON) {
            if (current != null) attribute.removeModifier(MODIFIER_ID);
            return;
        }
        double bonus = (target - raw) / factor;
        if (!Double.isFinite(bonus) || bonus <= 0) {
            if (current != null) attribute.removeModifier(MODIFIER_ID);
            return;
        }
        if (current == null || Math.abs(current.amount() - bonus) > EPSILON) {
            attribute.addOrUpdateTransientModifier(new AttributeModifier(MODIFIER_ID, bonus, AttributeModifier.Operation.ADD_VALUE));
        }
    }
}
