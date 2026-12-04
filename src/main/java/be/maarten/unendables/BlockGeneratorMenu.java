package be.maarten.unendables;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class BlockGeneratorMenu extends AbstractContainerMenu {
    private final BlockGeneratorBlockEntity generator;
    private final boolean perfected;

    public BlockGeneratorMenu(int id, Inventory inventory, boolean perfected) { this(id, inventory, new SimpleContainer(1), null, perfected); }
    public BlockGeneratorMenu(int id, Inventory inventory, Container template, BlockGeneratorBlockEntity generator) {
        this(id, inventory, template, generator, generator.isPerfected());
    }
    private BlockGeneratorMenu(int id, Inventory inventory, Container template, BlockGeneratorBlockEntity generator, boolean perfected) {
        super((perfected ? Unendables.PERFECTED_REPLICATOR_MENU : Unendables.STABILIZED_REPLICATOR_MENU).get(), id);
        this.generator = generator;
        this.perfected = perfected;
        addSlot(new Slot(template, 0, 80, 35) {
            @Override public boolean mayPlace(ItemStack stack) { return BlockGeneratorBlockEntity.validTemplate(stack, perfected); }
            @Override public int getMaxStackSize() { return 1; }
        });
        addStandardInventorySlots(inventory, 8, 84);
    }
    public boolean isPerfected() { return perfected; }

    @Override public boolean stillValid(Player player) {
        return generator == null || (!generator.isRemoved() && player.level() == generator.getLevel()
                && player.isWithinBlockInteractionRange(generator.getBlockPos(), 4.0));
    }

    @Override public ItemStack quickMoveStack(Player player, int index) {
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
