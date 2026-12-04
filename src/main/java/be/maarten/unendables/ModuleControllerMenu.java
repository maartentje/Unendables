package be.maarten.unendables;

import java.util.function.Supplier;
import net.minecraft.world.SimpleContainer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;

public class ModuleControllerMenu extends AbstractContainerMenu {
    public static final int COLUMNS = ModuleControllerViewport.COLUMNS;
    public static final int VISIBLE_ROWS = ModuleControllerViewport.VISIBLE_ROWS;
    public static final int VISIBLE_SLOTS = COLUMNS * VISIBLE_ROWS;
    private static final int SCROLL_BUTTON_BASE = 100;
    private final Inventory inventory;
    private final int controllerSlot;
    private final ItemStack controller;
    private final Supplier<ItemStack> source;
    private final boolean serverSide;
    private ItemContainerContents expectedContents;
    private final SimpleContainer storage;
    private final DataSlot revealedSlots = DataSlot.standalone();
    private int scrollRow;

    public ModuleControllerMenu(int id, Inventory inventory, int controllerSlot) {
        this(id, inventory, controllerSlot, inventory.getItem(controllerSlot), () -> inventory.getItem(controllerSlot));
    }

    public ModuleControllerMenu(int id, Inventory inventory, int controllerSlot, ItemStack controller, Supplier<ItemStack> source) {
        super(Unendables.MODULE_CONTROLLER_MENU.get(), id);
        this.inventory = inventory;
        this.controllerSlot = controllerSlot;
        this.controller = controller;
        this.source = source;
        this.serverSide = !inventory.player.level().isClientSide();
        this.expectedContents = controller.getOrDefault(Unendables.MODULE_STORAGE.get(), ItemContainerContents.EMPTY);
        this.storage = new SimpleContainer(ModuleStorage.read(controller).toArray(ItemStack[]::new)) {
            @Override public void setChanged() {
                revealNextSlot();
                if (serverSide && validController()) {
                    ModuleStorage.write(controller, getItems());
                    expectedContents = controller.getOrDefault(Unendables.MODULE_STORAGE.get(), ItemContainerContents.EMPTY);
                    inventory.setChanged();
                }
            }
        };
        int initialSlots = 1;
        for (int i = 0; i < ModuleStorage.CAPACITY; i++) {
            if (!storage.getItem(i).isEmpty()) initialSlots = Math.min(ModuleStorage.CAPACITY, i + 2);
        }
        revealedSlots.set(initialSlots);
        addDataSlot(revealedSlots);
        for (int i = 0; i < ModuleStorage.CAPACITY; i++) addSlot(createModuleSlot(i));
        for (int row = 0; row < 3; row++) for (int col = 0; col < 9; col++)
            addPlayerSlot(col + row * 9 + 9, 8 + col * 18, 103 + row * 18);
        for (int col = 0; col < 9; col++) addPlayerSlot(col, 8 + col * 18, 161);
    }

    private Slot createModuleSlot(int slot) {
        return new Slot(storage, slot, 8 + slot % COLUMNS * 18, 18 + (slot / COLUMNS - scrollRow) * 18) {
            @Override public boolean isActive() { return slot < getRevealedSlots() && slot / COLUMNS >= scrollRow && slot / COLUMNS < scrollRow + VISIBLE_ROWS; }
            @Override public boolean mayPickup(Player player) { return isActive(); }
            @Override public boolean mayPlace(ItemStack stack) { return isActive() && ModuleStorage.canInsert(storage.getItems(), slot, stack); }
            @Override public int getMaxStackSize() { return 1; }
        };
    }

    public int getRevealedSlots() { return Math.clamp(revealedSlots.get(), 1, ModuleStorage.CAPACITY); }
    public int getScrollRow() { return scrollRow; }
    public int getMaxScrollRow() { return ModuleControllerViewport.maxScroll(getRevealedSlots()); }

    public void setScrollRow(int row) {
        int next = ModuleControllerViewport.clampRow(row, getRevealedSlots());
        if (next == scrollRow) return;
        scrollRow = next;
        resetQuickCraft();
        if (!serverSide) {
            for (int i = 0; i < ModuleStorage.CAPACITY; i++) {
                Slot slot = createModuleSlot(i);
                slot.index = i;
                slots.set(i, slot);
            }
        }
    }

    public static int scrollButton(int row) { return SCROLL_BUTTON_BASE + row; }

    @Override public boolean clickMenuButton(Player player, int id) {
        int row = id - SCROLL_BUTTON_BASE;
        if (!validController() || row < 0 || row > getMaxScrollRow()) return false;
        setScrollRow(row);
        return true;
    }

    private void revealNextSlot() {
        int revealed = getRevealedSlots();
        while (revealed < ModuleStorage.CAPACITY && !storage.getItem(revealed - 1).isEmpty()) revealed++;
        revealedSlots.set(revealed);
    }

    private void addPlayerSlot(int index, int x, int y) {
        addSlot(new Slot(inventory, index, x, y) {
            @Override public boolean mayPickup(Player player) { return index != controllerSlot; }
            @Override public boolean mayPlace(ItemStack stack) { return index != controllerSlot; }
        });
    }

    private boolean validController() {
        return inventory.player.isAlive() && originalControllerAvailable();
    }

    private boolean originalControllerAvailable() {
        return source.get() == controller
                && controller.is(Unendables.MODULE_CONTROLLER.get()) && controller.getCount() == 1
                && expectedContents.equals(controller.getOrDefault(Unendables.MODULE_STORAGE.get(), ItemContainerContents.EMPTY));
    }

    public boolean ownsController(ItemStack stack) { return !stack.isEmpty() && stack == controller; }

    @Override public boolean stillValid(Player player) { return !serverSide || validController(); }

    @Override public void clicked(int slotIndex, int button, ContainerInput input, Player player) {
        if (serverSide && !validController()) {
            player.closeContainer();
            return;
        }
        if (slotIndex >= 0 && slotIndex < slots.size()) {
            Slot slot = slots.get(slotIndex);
            if (slotIndex < ModuleStorage.CAPACITY && !slot.isActive()) return;
            if (slot.container == inventory && slot.getContainerSlot() == controllerSlot) return;
            if (slotIndex < ModuleStorage.CAPACITY && input == ContainerInput.PICKUP && button == 1
                    && getCarried().isEmpty() && slot.getItem().getItem() instanceof ModuleItem) {
                if (serverSide && AvailabilityConfig.isEnabled(Unendables.MODULE_CONTROLLER)) {
                    ItemStack module = slot.getItem();
                    if (ModuleItem.isActive(module) || AvailabilityConfig.isEnabled(module.getItem())) {
                        ModuleItem.setActive(module, !ModuleItem.isActive(module));
                        slot.setChanged();
                        if (player instanceof ServerPlayer serverPlayer)
                            ActiveModules.updateOverview(serverPlayer, ActiveModules.collect(serverPlayer));
                    }
                }
                return;
            }
        }
        if (input == ContainerInput.SWAP && button == controllerSlot) return;
        super.clicked(slotIndex, button, input, player);
    }

    @Override public ItemStack quickMoveStack(Player player, int index) {
        if (index < 0 || index >= slots.size() || serverSide && !validController()) return ItemStack.EMPTY;
        Slot slot = slots.get(index);
        if (!slot.hasItem() || !slot.mayPickup(player)) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();
        if (index < ModuleStorage.CAPACITY) {
            if (!moveItemStackTo(stack, ModuleStorage.CAPACITY, slots.size(), true)) return ItemStack.EMPTY;
        } else {
            int destination = -1;
            for (int i = 0; i < getRevealedSlots(); i++) {
                if (storage.getItem(i).isEmpty() && ModuleStorage.canInsert(storage.getItems(), i, stack)) { destination = i; break; }
            }
            if (destination < 0) return ItemStack.EMPTY;
            storage.setItem(destination, stack.split(1));
        }
        if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY); else slot.setChanged();
        slot.onTake(player, stack);
        return original;
    }

    @Override public void removed(Player player) {
        // The contents were saved on every change; never compact into a replacement stack.
        if (serverSide && originalControllerAvailable()) {
            ModuleStorage.write(controller, ModuleStorage.compact(storage.getItems()));
            expectedContents = controller.getOrDefault(Unendables.MODULE_STORAGE.get(), ItemContainerContents.EMPTY);
            inventory.setChanged();
        }
        super.removed(player);
    }
}
