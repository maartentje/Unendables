package be.maarten.unendables.client;

import be.maarten.unendables.ModuleControllerMenu;
import be.maarten.unendables.ModuleControllerViewport;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

public class ModuleControllerScreen extends AbstractContainerScreen<ModuleControllerMenu> {
    private static final Identifier BACKGROUND = Identifier.withDefaultNamespace("textures/gui/container/generic_54.png");
    private static final Identifier SCROLLER = Identifier.withDefaultNamespace("container/stonecutter/scroller");
    private static final int TRACK_X = 170;
    private static final int TRACK_Y = 17;
    private static final int TRACK_WIDTH = 6;
    private static final int TRACK_HEIGHT = ModuleControllerViewport.TRACK_HEIGHT;
    private boolean scrolling;
    private boolean mouseDown;
    private double dragOffset;

    public ModuleControllerScreen(ModuleControllerMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 176, 186);
        inventoryLabelY = imageHeight - 94;
    }

    @Override public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        super.extractBackground(graphics, mouseX, mouseY, delta);
        graphics.blit(RenderPipelines.GUI_TEXTURED, BACKGROUND, leftPos, topPos, 0.0F, 0.0F, imageWidth, 89, 256, 256);
        graphics.fill(leftPos + 7, topPos + 17, leftPos + 169, topPos + 89, 0xffc6c6c6);
        int first = ModuleControllerViewport.firstSlot(menu.getScrollRow(), menu.getRevealedSlots());
        int visible = Math.min(ModuleControllerMenu.VISIBLE_SLOTS, menu.getRevealedSlots() - first);
        for (int i = 0; i < visible; i++) {
            int x = leftPos + 7 + i % ModuleControllerMenu.COLUMNS * 18;
            int y = topPos + 17 + i / ModuleControllerMenu.COLUMNS * 18;
            graphics.blit(RenderPipelines.GUI_TEXTURED, BACKGROUND, x, y, 7.0F, 17.0F, 18, 18, 256, 256);
        }
        graphics.blit(RenderPipelines.GUI_TEXTURED, BACKGROUND, leftPos, topPos + 89, 0.0F, 126.0F, imageWidth, 96, 256, 256);
        if (menu.getMaxScrollRow() > 0) {
            int height = thumbHeight();
            int y = thumbTop();
            graphics.fill(leftPos + TRACK_X, topPos + TRACK_Y, leftPos + TRACK_X + TRACK_WIDTH, topPos + TRACK_Y + TRACK_HEIGHT, 0xff555555);
            graphics.blitSprite(RenderPipelines.GUI_TEXTURED, SCROLLER, leftPos + TRACK_X, topPos + y, TRACK_WIDTH, height);
        }
    }

    private int thumbHeight() {
        return ModuleControllerViewport.thumbHeight(menu.getRevealedSlots());
    }

    private int thumbTop() {
        return TRACK_Y + ModuleControllerViewport.thumbOffset(menu.getScrollRow(), menu.getRevealedSlots());
    }

    private void scrollTo(int row) {
        int previous = menu.getScrollRow();
        menu.setScrollRow(row);
        if (previous != menu.getScrollRow())
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, ModuleControllerMenu.scrollButton(menu.getScrollRow()));
    }

    @Override public boolean mouseScrolled(double x, double y, double scrollX, double scrollY) {
        if (!mouseDown && !scrolling && menu.getMaxScrollRow() > 0 && x >= leftPos + 7 && x < leftPos + 176
                && y >= topPos + TRACK_Y && y < topPos + TRACK_Y + TRACK_HEIGHT && scrollY != 0) {
            scrollTo(menu.getScrollRow() + (scrollY > 0 ? -1 : 1));
            return true;
        }
        return super.mouseScrolled(x, y, scrollX, scrollY);
    }

    @Override public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (!mouseDown && event.button() == 0 && menu.getMaxScrollRow() > 0
                && event.x() >= leftPos + TRACK_X && event.x() < leftPos + TRACK_X + TRACK_WIDTH
                && event.y() >= topPos + TRACK_Y && event.y() < topPos + TRACK_Y + TRACK_HEIGHT) {
            scrolling = true;
            double relative = event.y() - topPos;
            dragOffset = relative >= thumbTop() && relative < thumbTop() + thumbHeight() ? relative - thumbTop() : thumbHeight() / 2.0;
            dragTo(event.y());
            return true;
        }
        if (event.button() == 0 || event.button() == 1) mouseDown = true;
        return super.mouseClicked(event, doubleClick);
    }

    private void dragTo(double y) {
        double position = (y - topPos - TRACK_Y - dragOffset) / (TRACK_HEIGHT - thumbHeight());
        scrollTo((int) Math.round(Math.clamp(position, 0.0, 1.0) * menu.getMaxScrollRow()));
    }

    @Override public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        if (scrolling) { dragTo(event.y()); return true; }
        return super.mouseDragged(event, dx, dy);
    }

    @Override public boolean mouseReleased(MouseButtonEvent event) {
        mouseDown = false;
        if (scrolling) { scrolling = false; return true; }
        return super.mouseReleased(event);
    }
}
