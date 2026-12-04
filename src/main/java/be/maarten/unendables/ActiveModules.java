package be.maarten.unendables;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.fml.ModList;
import be.maarten.unendables.integration.curios.CuriosIntegration;

/** Shared module source discovery for effects and their server-authoritative overview. */
public final class ActiveModules {
    private static final Map<ServerPlayer, List<Identifier>> LAST_SENT = new WeakHashMap<>();
    private ActiveModules() {}

    public static List<Item> collect(ServerPlayer player) {
        List<Item> modules = new ArrayList<>();
        Inventory inventory = player.getInventory();
        for (int slot = 0; slot <= Inventory.SLOT_OFFHAND; slot++) {
            if (slot >= Inventory.INVENTORY_SIZE && slot != Inventory.SLOT_OFFHAND) continue;
            ItemStack stack = inventory.getItem(slot);
            addSource(modules, stack);
        }
        if (ModList.get().isLoaded("curios")) CuriosIntegration.forEachEquipped(player, stack -> addSource(modules, stack));
        modules.sort(Comparator.comparing(item -> BuiltInRegistries.ITEM.getKey(item).toString()));
        return modules;
    }

    private static void addSource(List<Item> modules, ItemStack stack) {
        addActiveModule(modules, stack);
        if (stack.is(Unendables.MODULE_CONTROLLER.get()) && AvailabilityConfig.isEnabled(Unendables.MODULE_CONTROLLER)) {
            ItemContainerContents contents = stack.getOrDefault(Unendables.MODULE_STORAGE.get(), ItemContainerContents.EMPTY);
            // Ignore oversized, invalid storage rather than treating inaccessible entries as modules.
            if (contents.getSlots() <= ModuleStorage.CAPACITY) {
                for (var module : contents.nonEmptyItems()) addActiveModule(modules, module);
            }
        }
    }

    private static void addActiveModule(List<Item> modules, ItemInstance source) {
        Item item = source.typeHolder().value();
        if (item instanceof ModuleItem && ModuleItem.isActive(source) && AvailabilityConfig.isEnabled(item) && !modules.contains(item)) modules.add(item);
    }

    public static void updateOverview(ServerPlayer player, List<Item> modules) {
        var effect = Unendables.UNENDING_EFFECTS.getDelegate();
        if (modules.isEmpty()) {
            if (player.hasEffect(effect)) player.removeEffect(effect);
        } else if (!player.hasEffect(effect)) {
            player.addEffect(new MobEffectInstance(effect, MobEffectInstance.INFINITE_DURATION, 0, false, false, true));
        }
        List<Identifier> ids = modules.stream().map(BuiltInRegistries.ITEM::getKey).toList();
        if (!ids.equals(LAST_SENT.get(player))) {
            LAST_SENT.put(player, ids);
            PacketDistributor.sendToPlayer(player, new ModuleOverviewPayload(ids));
        }
    }
}
