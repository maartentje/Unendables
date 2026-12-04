package be.maarten.unendables;

import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

@EventBusSubscriber(modid = Unendables.MODID)
public final class InstantMiningModuleEffects {
    private InstantMiningModuleEffects() {}

    @SubscribeEvent
    public static void onBreakSpeed(PlayerEvent.BreakSpeed event) {
        if (event.getEntity() instanceof ServerPlayer player
                && ActiveModules.collect(player).contains(Unendables.INSTANT_MINING_MODULE.get())) {
            applySpeed(event);
        }
    }

    public static void applySpeed(PlayerEvent.BreakSpeed event) {
        event.getPosition().ifPresent(pos -> {
            var player = event.getEntity();
            var state = event.getState();
            var tool = player.getMainHandItem();
            float hardness = state.getDestroySpeed(player.level(), pos);
            if (tool.isEmpty() || !(tool.getDestroySpeed(state) > 1.0F)
                    || hardness < 0 || !Float.isFinite(hardness)
                    || !player.hasCorrectToolForDrops(state, player.level(), pos)) return;
            // Vanilla divides speed by hardness and 30 for a harvestable block.
            float speed = (float) Math.min(Float.MAX_VALUE, hardness * 30.01D);
            event.setNewSpeed(Math.max(event.getNewSpeed(), speed));
        });
    }
}
