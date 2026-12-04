package be.maarten.unendables;

import net.minecraft.core.BlockPos;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import org.jspecify.annotations.Nullable;

public class PerfectedFluidReplicatorMenu extends AbstractContainerMenu {
    public static final int CLEAR_BUTTON = 0;
    private final @Nullable PerfectedFluidReplicatorBlockEntity machine;

    public PerfectedFluidReplicatorMenu(int id, Inventory inventory, BlockPos pos) {
        this(id, inventory, inventory.player.level().getBlockEntity(pos) instanceof PerfectedFluidReplicatorBlockEntity found ? found : null);
    }

    public PerfectedFluidReplicatorMenu(int id, Inventory inventory, @Nullable PerfectedFluidReplicatorBlockEntity machine) {
        super(Unendables.PERFECTED_FLUID_REPLICATOR_MENU.get(), id);
        this.machine = machine;
        addSlot(new Slot(machine == null ? new SimpleContainer(1) : machine.container, 0, 54, 29) {
            @Override public boolean mayPlace(ItemStack stack) { return machine != null && machine.acceptsContainer(stack); }
            @Override public int getMaxStackSize() { return 1; }
        });
        addStandardInventorySlots(inventory, 8, 84);
    }

    public FluidResource getTemplate() { return machine == null ? FluidResource.EMPTY : machine.getTemplate(); }
    public boolean canClear() { return machine != null && machine.hasTemplate() && !getSlot(0).hasItem(); }

    @Override public boolean clickMenuButton(Player player, int id) {
        if (id != CLEAR_BUTTON || player.containerMenu != this || !stillValid(player) || !canClear()) return false;
        machine.clearTemplate();
        return true;
    }

    @Override public boolean stillValid(Player player) {
        return machine != null && !machine.isRemoved() && player.level() == machine.getLevel()
                && player.level().getBlockEntity(machine.getBlockPos()) == machine
                && player.isWithinBlockInteractionRange(machine.getBlockPos(), 4.0);
    }

    @Override public ItemStack quickMoveStack(Player player, int index) {
        if (index < 0 || index >= slots.size()) return ItemStack.EMPTY;
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();
        if (index == 0) {
            if (!moveItemStackTo(stack, 1, slots.size(), true)) return ItemStack.EMPTY;
        } else if (!moveItemStackTo(stack, 0, 1, false)) return ItemStack.EMPTY;
        if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY); else slot.setChanged();
        slot.onTake(player, stack);
        return original;
    }
}
