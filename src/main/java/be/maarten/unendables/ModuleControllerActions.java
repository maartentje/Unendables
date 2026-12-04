package be.maarten.unendables;

import be.maarten.unendables.integration.curios.CuriosIntegration;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.neoforged.fml.ModList;

public final class ModuleControllerActions {
    private ModuleControllerActions() {}

    public static void handle(ServerPlayer player, boolean toggle) {
        if (!player.isAlive() || player.isSpectator() || player.containerMenu != player.inventoryMenu) return;
        if (toggle) {
            List<ItemStack> equipped = new ArrayList<>();
            if (ModList.get().isLoaded("curios")) CuriosIntegration.forEachController(player, equipped::add);
            toggleAll(player, equipped);
        } else if (ModList.get().isLoaded("curios")) {
            var source = CuriosIntegration.firstController(player);
            if (source.isPresent()) openEquippedController(player, source.get());
            else openInventoryController(player);
        } else openInventoryController(player);
    }

    private static void openEquippedController(ServerPlayer player, java.util.function.Supplier<ItemStack> source) {
        ItemStack stack = source.get();
        if (!stack.is(Unendables.MODULE_CONTROLLER.get()) || stack.getCount() != 1
                || stack.getOrDefault(Unendables.MODULE_STORAGE.get(), ItemContainerContents.EMPTY).getSlots() > ModuleStorage.CAPACITY) return;
        player.openMenu(new SimpleMenuProvider((id, inv, opener) -> new ModuleControllerMenu(id, inv, -1, stack, source),
                Component.translatable("item.unendables.module_controller")), buffer -> {
                    buffer.writeVarInt(-1);
                    ItemStack.STREAM_CODEC.encode(buffer, stack);
                });
    }

    private static void openInventoryController(ServerPlayer player) {
        Inventory inventory = player.getInventory();
        int selected = inventory.getSelectedSlot();
        int slot = inventory.getItem(selected).is(Unendables.MODULE_CONTROLLER.get()) ? selected
                : inventory.getItem(Inventory.SLOT_OFFHAND).is(Unendables.MODULE_CONTROLLER.get()) ? Inventory.SLOT_OFFHAND : -1;
        if (slot < 0) for (int i = 0; i < Inventory.INVENTORY_SIZE; i++) {
            if (inventory.getItem(i).is(Unendables.MODULE_CONTROLLER.get())) { slot = i; break; }
        }
        if (slot < 0 || inventory.getItem(slot).getOrDefault(Unendables.MODULE_STORAGE.get(), ItemContainerContents.EMPTY).getSlots() > ModuleStorage.CAPACITY) return;
        final int source = slot;
        player.openMenu(new SimpleMenuProvider((id, inv, opener) -> new ModuleControllerMenu(id, inv, source),
                Component.translatable("item.unendables.module_controller")), buffer -> buffer.writeVarInt(source));
    }

    private static void toggleAll(ServerPlayer player, List<ItemStack> controllers) {
        if (!AvailabilityConfig.isEnabled(Unendables.MODULE_CONTROLLER)) return;
        Inventory inventory = player.getInventory();
        for (int i = 0; i <= Inventory.SLOT_OFFHAND; i++) {
            if (i >= Inventory.INVENTORY_SIZE && i != Inventory.SLOT_OFFHAND) continue;
            ItemStack stack = inventory.getItem(i);
            if (stack.is(Unendables.MODULE_CONTROLLER.get())) controllers.add(stack);
        }
        List<List<ItemStack>> contents = new ArrayList<>();
        List<ItemStack> valid = new ArrayList<>();
        boolean found = false;
        boolean allActive = true;
        for (ItemStack controller : controllers) {
            if (controller.getOrDefault(Unendables.MODULE_STORAGE.get(), ItemContainerContents.EMPTY).getSlots() > ModuleStorage.CAPACITY) continue;
            List<ItemStack> stacks = ModuleStorage.read(controller);
            valid.add(controller);
            contents.add(stacks);
            for (ItemStack stack : stacks) {
                if (stack.getItem() instanceof ModuleItem && AvailabilityConfig.isEnabled(stack.getItem())) {
                    found = true;
                    allActive &= ModuleItem.isActive(stack);
                }
            }
        }
        if (!found) return;
        boolean active = !allActive;
        for (int i = 0; i < valid.size(); i++) ModuleStorage.setAvailable(valid.get(i), contents.get(i), active);
        inventory.setChanged();
        ActiveModules.updateOverview(player, ActiveModules.collect(player));
        player.sendOverlayMessage(Component.translatable(active ? "message.unendables.modules_activated" : "message.unendables.modules_deactivated")
                .withStyle(active ? ChatFormatting.GREEN : ChatFormatting.RED));
    }
}
