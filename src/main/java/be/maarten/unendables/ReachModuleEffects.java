package be.maarten.unendables;

import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

@EventBusSubscriber(modid = Unendables.MODID)
public final class ReachModuleEffects {
    private static final Identifier BLOCK_ID = Identifier.fromNamespaceAndPath(Unendables.MODID, "reach_module_block");
    private static final Identifier ENTITY_ID = Identifier.fromNamespaceAndPath(Unendables.MODID, "reach_module_entity");

    private ReachModuleEffects() {}

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Pre event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        boolean active = player.isAlive() && !player.isSpectator()
                && ActiveModules.collect(player).contains(Unendables.REACH_MODULE.get());
        update(player.getAttribute(Attributes.BLOCK_INTERACTION_RANGE), BLOCK_ID, active ? ItemConfig.reachBlock() : 0.0);
        update(player.getAttribute(Attributes.ENTITY_INTERACTION_RANGE), ENTITY_ID, active ? ItemConfig.reachEntity() : 0.0);
    }

    private static void update(AttributeInstance attribute, Identifier id, double amount) {
        if (attribute == null) return;
        AttributeModifier current = attribute.getModifier(id);
        if (!Double.isFinite(amount) || amount <= 0.0) {
            if (current != null) attribute.removeModifier(id);
        } else if (current == null || current.amount() != amount || current.operation() != AttributeModifier.Operation.ADD_VALUE) {
            attribute.addOrUpdateTransientModifier(new AttributeModifier(id, amount, AttributeModifier.Operation.ADD_VALUE));
        }
    }
}
