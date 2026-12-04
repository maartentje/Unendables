package be.maarten.unendables;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.transaction.Transaction;

@EventBusSubscriber(modid = Unendables.MODID)
public final class ChargingModuleEffects {
    private ChargingModuleEffects() {}

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || !player.isAlive() || player.isSpectator()
                || !AvailabilityConfig.isEnabled(Unendables.CHARGING_MODULE)
                || !ActiveModules.collect(player).contains(Unendables.CHARGING_MODULE.get())) return;

        Inventory inventory = player.getInventory();
        int slots = Inventory.SLOT_OFFHAND + 1;
        int start = Math.floorMod(player.tickCount + player.getId(), slots);
        int remaining = ItemConfig.chargingOutput();
        boolean changed = false;
        for (int i = 0; i < slots && remaining > 0; i++) {
            ItemStack stack = inventory.getItem((start + i) % slots);
            if (stack.isEmpty()) continue;
            var energy = ItemAccess.forStack(stack).oneByOne().getCapability(Capabilities.Energy.ITEM);
            if (energy == null) continue;
            try (Transaction transaction = Transaction.openRoot()) {
                int accepted = energy.insert(remaining, transaction);
                if (accepted > 0) {
                    transaction.commit();
                    remaining -= accepted;
                    changed = true;
                }
            }
        }
        if (changed) {
            inventory.setChanged();
            player.containerMenu.broadcastChanges();
        }
    }
}
