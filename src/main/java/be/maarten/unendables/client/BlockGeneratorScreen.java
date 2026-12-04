package be.maarten.unendables.client;

import be.maarten.unendables.BlockGeneratorBlockEntity;
import be.maarten.unendables.BlockGeneratorMenu;
import java.util.List;
import java.util.Optional;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

public class BlockGeneratorScreen extends AbstractContainerScreen<BlockGeneratorMenu> {
    private List<ItemStack> choices = List.of();
    private long previewSecond = Long.MIN_VALUE;
    public BlockGeneratorScreen(BlockGeneratorMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 176, 166);
        inventoryLabelY = 72;
    }

    @Override protected void extractTooltip(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        if (hoveredSlot == menu.getSlot(0) && !menu.getSlot(0).hasItem()) {
            var tooltip = new java.util.ArrayList<Component>();
            ReplicatorTooltip.addAcceptedTags(tooltip, menu.isPerfected());
            graphics.setTooltipForNextFrame(font, tooltip, Optional.empty(), mouseX, mouseY);
        } else {
            super.extractTooltip(graphics, mouseX, mouseY);
        }
    }

    @Override public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        super.extractBackground(graphics, mouseX, mouseY, delta);
        int x = leftPos;
        int y = topPos;
        graphics.fill(x, y, x + imageWidth, y + imageHeight, 0xffc6c6c6);
        graphics.outline(x, y, imageWidth, imageHeight, 0xff373737);
        slotBackground(graphics, x + 80, y + 35);
        for (int row = 0; row < 3; row++) for (int col = 0; col < 9; col++) slotBackground(graphics, x + 8 + col * 18, y + 84 + row * 18);
        for (int col = 0; col < 9; col++) slotBackground(graphics, x + 8 + col * 18, y + 142);
        if (!menu.getSlot(0).hasItem() && minecraft.level != null) {
            long second = minecraft.level.getGameTime() / 20;
            if (second != previewSecond) {
                choices = BuiltInRegistries.ITEM.listElements().filter(holder -> holder.is(BlockGeneratorBlockEntity.BASIC) || (menu.isPerfected() && holder.is(BlockGeneratorBlockEntity.ADVANCED)))
                        .map(holder -> new ItemStack(holder.value())).toList();
                previewSecond = second;
            }
            if (!choices.isEmpty()) {
                int index = (int) Math.floorMod(minecraft.level.getGameTime() / 20, (long) choices.size());
                graphics.fakeItem(choices.get(index), x + 80, y + 35);
                graphics.fill(x + 80, y + 35, x + 96, y + 51, 0x80c6c6c6);
            }
        }
    }

    private static void slotBackground(GuiGraphicsExtractor graphics, int x, int y) {
        graphics.fill(x - 1, y - 1, x + 17, y + 17, 0xff8b8b8b);
        graphics.outline(x - 1, y - 1, 18, 18, 0xff555555);
    }
}
