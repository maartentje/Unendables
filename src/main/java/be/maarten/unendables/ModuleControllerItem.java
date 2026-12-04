package be.maarten.unendables;

import net.minecraft.network.chat.Component;
import net.minecraft.ChatFormatting;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingSwapItemsEvent;

@EventBusSubscriber(modid = Unendables.MODID)
public class ModuleControllerItem extends Item {
    public ModuleControllerItem(Properties properties) { super(properties); }

    @Override public boolean isFoil(ItemStack stack) { return true; }

    @Override public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (player instanceof ServerPlayer serverPlayer) {
            int slot = hand == InteractionHand.OFF_HAND ? Inventory.SLOT_OFFHAND : player.getInventory().getSelectedSlot();
            ItemStack stack = player.getInventory().getItem(slot);
            // Never truncate malformed or future larger storage when opening this version of the menu.
            if (stack.getOrDefault(Unendables.MODULE_STORAGE.get(), ItemContainerContents.EMPTY).getSlots() > ModuleStorage.CAPACITY)
                return InteractionResult.FAIL;
            if (player.isShiftKeyDown()) {
                if (AvailabilityConfig.isEnabled(Unendables.MODULE_CONTROLLER)) {
                    Boolean active = ModuleStorage.toggleAvailable(stack);
                    if (active != null) {
                        player.getInventory().setChanged();
                        ActiveModules.updateOverview(serverPlayer, ActiveModules.collect(serverPlayer));
                        serverPlayer.sendOverlayMessage(Component.translatable(active
                                ? "message.unendables.modules_activated" : "message.unendables.modules_deactivated")
                                .withStyle(active ? ChatFormatting.GREEN : ChatFormatting.RED));
                    }
                }
                return InteractionResult.SUCCESS;
            }
            serverPlayer.openMenu(new SimpleMenuProvider(
                    (id, inventory, opener) -> new ModuleControllerMenu(id, inventory, slot),
                    Component.translatable("item.unendables.module_controller")), buffer -> buffer.writeVarInt(slot));
        }
        return InteractionResult.SUCCESS;
    }

    @Override public boolean onDroppedByPlayer(ItemStack stack, Player player) {
        return !(player.containerMenu instanceof ModuleControllerMenu menu && menu.ownsController(stack));
    }

    @SubscribeEvent
    public static void onSwapHands(LivingSwapItemsEvent.Hands event) {
        if (event.getEntity() instanceof Player player && player.containerMenu instanceof ModuleControllerMenu menu
                && (menu.ownsController(player.getMainHandItem()) || menu.ownsController(player.getOffhandItem()))) {
            event.setCanceled(true);
        }
    }
}
