package be.maarten.unendables;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;

/** Helpers for the controller's stack-owned, component-preserving module storage. */
public final class ModuleStorage {
    public static final int CAPACITY = 90;

    private ModuleStorage() {}

    public static NonNullList<ItemStack> read(ItemStack controller) {
        NonNullList<ItemStack> stacks = NonNullList.withSize(CAPACITY, ItemStack.EMPTY);
        ItemContainerContents contents = controller.getOrDefault(Unendables.MODULE_STORAGE.get(), ItemContainerContents.EMPTY);
        if (contents.getSlots() > CAPACITY) throw new IllegalStateException("Module storage exceeds capacity");
        contents.copyInto(stacks);
        return stacks;
    }

    /** A replacement may retain the item already in its own slot, but not duplicate another slot. */
    public static boolean canInsert(List<ItemStack> stacks, int slot, ItemStack candidate) {
        if (slot < 0 || slot >= CAPACITY || slot >= stacks.size() || candidate.isEmpty()
                || !(candidate.getItem() instanceof ModuleItem) || candidate.getCount() != 1
                || !Unendables.MODID.equals(BuiltInRegistries.ITEM.getKey(candidate.getItem()).getNamespace())) return false;
        for (int i = 0; i < stacks.size(); i++) {
            if (i != slot && !stacks.get(i).isEmpty() && stacks.get(i).getItem() == candidate.getItem()) return false;
        }
        return true;
    }

    /** Call only with storage already validated by the authoritative menu. */
    public static void write(ItemStack controller, List<ItemStack> stacks) {
        if (stacks.size() > CAPACITY) throw new IllegalArgumentException("Too many module slots");
        ItemContainerContents contents = ItemContainerContents.fromItems(stacks);
        if (!contents.equals(controller.getOrDefault(Unendables.MODULE_STORAGE.get(), ItemContainerContents.EMPTY))) {
            if (contents.equals(ItemContainerContents.EMPTY)) controller.remove(Unendables.MODULE_STORAGE.get());
            else controller.set(Unendables.MODULE_STORAGE.get(), contents);
        }
    }

    public static List<ItemStack> compact(List<ItemStack> stacks) {
        List<ItemStack> compacted = new ArrayList<>();
        for (ItemStack stack : stacks) if (!stack.isEmpty()) compacted.add(stack.copy());
        return compacted;
    }

    /** Returns the new state, or null when no available modules were found. */
    public static Boolean toggleAvailable(ItemStack controller) {
        List<ItemStack> stacks = read(controller);
        boolean found = false;
        boolean allActive = true;
        for (ItemStack stack : stacks) {
            if (stack.getItem() instanceof ModuleItem && AvailabilityConfig.isEnabled(stack.getItem())) {
                found = true;
                allActive &= ModuleItem.isActive(stack);
            }
        }
        if (!found) return null;
        boolean active = !allActive;
        setAvailable(controller, stacks, active);
        return active;
    }

    public static void setAvailable(ItemStack controller, List<ItemStack> stacks, boolean active) {
        for (ItemStack stack : stacks) {
            if (stack.getItem() instanceof ModuleItem && AvailabilityConfig.isEnabled(stack.getItem())
                    && ModuleItem.isActive(stack) != active) ModuleItem.setActive(stack, active);
        }
        write(controller, stacks);
    }
}
