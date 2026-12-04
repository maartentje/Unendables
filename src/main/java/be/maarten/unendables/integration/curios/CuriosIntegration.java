package be.maarten.unendables.integration.curios;

import be.maarten.unendables.ModuleItem;
import be.maarten.unendables.Unendables;
import java.util.function.Consumer;
import java.util.function.Supplier;
import java.util.Optional;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.CuriosApi;

/** Loaded only when Curios is present; effect execution remains in the shared module system. */
public final class CuriosIntegration {
    private CuriosIntegration() {}

    public static Optional<Supplier<ItemStack>> firstController(ServerPlayer player) {
        return CuriosApi.getCuriosInventory(player).flatMap(inventory -> inventory.findFirstCurio(stack -> stack.is(Unendables.MODULE_CONTROLLER.get())))
                .map(result -> {
                    String identifier = result.slotContext().identifier();
                    int index = result.slotContext().index();
                    return () -> CuriosApi.getCuriosInventory(player)
                            .flatMap(inventory -> inventory.findCurio(identifier, index, false))
                            .map(found -> found.stack()).orElse(ItemStack.EMPTY);
                });
    }

    public static void forEachController(ServerPlayer player, Consumer<ItemStack> consumer) {
        CuriosApi.getCuriosInventory(player).ifPresent(inventory -> {
            for (var result : inventory.findCurios(stack -> stack.is(Unendables.MODULE_CONTROLLER.get()))) consumer.accept(result.stack());
        });
    }

    public static void forEachEquipped(ServerPlayer player, Consumer<ItemStack> consumer) {
        CuriosApi.getCuriosInventory(player).ifPresent(inventory -> {
            for (var result : inventory.findCurios(stack -> stack.getItem() instanceof ModuleItem
                    || stack.is(Unendables.MODULE_CONTROLLER.get()), false, "unendables:module_sources")) {
                consumer.accept(result.stack());
            }
        });
    }
}
