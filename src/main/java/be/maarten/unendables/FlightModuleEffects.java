package be.maarten.unendables;

import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

@EventBusSubscriber(modid = Unendables.MODID)
public final class FlightModuleEffects {
    private static final Identifier FLIGHT_MODIFIER_ID = Identifier.fromNamespaceAndPath(Unendables.MODID, "flight_module");
    private static final AttributeModifier FLIGHT_MODIFIER = new AttributeModifier(FLIGHT_MODIFIER_ID, 1, AttributeModifier.Operation.ADD_VALUE);
    private static final int CHECK_INTERVAL = 5;

    private FlightModuleEffects() {}

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Pre event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        AttributeInstance flight = player.getAttribute(NeoForgeMod.CREATIVE_FLIGHT);
        if (flight == null) return;
        if (!player.isAlive() || player.isCreative() || player.isSpectator()) {
            removeFlightModifier(player, flight);
            return;
        }
        if (player.tickCount % CHECK_INTERVAL != 0) return;
        var modules = ActiveModules.collect(player);
        boolean active = modules.contains(Unendables.FLIGHT_MODULE.get());
        if (active) {
            if (!flight.hasModifier(FLIGHT_MODIFIER_ID)) flight.addTransientModifier(FLIGHT_MODIFIER);
        } else {
            removeFlightModifier(player, flight);
        }
    }

    private static void removeFlightModifier(ServerPlayer player, AttributeInstance flight) {
        if (flight.removeModifier(FLIGHT_MODIFIER_ID) && !player.mayFly() && player.getAbilities().flying) {
            player.getAbilities().flying = false;
            player.onUpdateAbilities();
        }
    }
}
