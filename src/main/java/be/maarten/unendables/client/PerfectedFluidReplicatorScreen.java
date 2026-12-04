package be.maarten.unendables.client;

import be.maarten.unendables.PerfectedFluidReplicatorBlockEntity;
import be.maarten.unendables.PerfectedFluidReplicatorMenu;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.transfer.fluid.FluidResource;

public class PerfectedFluidReplicatorScreen extends AbstractContainerScreen<PerfectedFluidReplicatorMenu> {
    private static final int BAR_X = 121, BAR_Y = 22, BAR_WIDTH = 14, BAR_HEIGHT = 42;
    private Button clearButton;

    public PerfectedFluidReplicatorScreen(PerfectedFluidReplicatorMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 176, 166);
        inventoryLabelY = 72;
    }

    @Override protected void init() {
        super.init();
        clearButton = addRenderableWidget(Button.builder(Component.translatable("screen.unendables.fluid_replicator.clear"), button -> {
            if (minecraft.gameMode != null) minecraft.gameMode.handleInventoryButtonClick(menu.containerId, PerfectedFluidReplicatorMenu.CLEAR_BUTTON);
        }).bounds(leftPos + 34, topPos + 54, 80, 16).build());
        clearButton.active = menu.canClear();
    }

    @Override public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        clearButton.active = menu.canClear();
        super.extractRenderState(graphics, mouseX, mouseY, delta);
    }

    @Override protected void extractTooltip(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        if (hoveredSlot == menu.getSlot(0) && !menu.getSlot(0).hasItem()) {
            List<Component> tooltip = new ArrayList<>();
            tooltip.add(Component.translatable("screen.unendables.fluid_replicator.container_hint").withStyle(ChatFormatting.GRAY));
            tooltip.add(Component.translatable("screen.unendables.fluid_replicator.pipe_hint").withStyle(ChatFormatting.GRAY));
            ReplicatorTooltip.addAcceptedFluidTag(tooltip);
            graphics.setTooltipForNextFrame(font, tooltip, Optional.empty(), mouseX, mouseY);
        } else if (mouseX >= leftPos + BAR_X && mouseX < leftPos + BAR_X + BAR_WIDTH
                && mouseY >= topPos + BAR_Y && mouseY < topPos + BAR_Y + BAR_HEIGHT) {
            FluidResource fluid = displayedFluid();
            graphics.setTooltipForNextFrame(font, List.of(fluid.isEmpty()
                            ? Component.translatable("screen.unendables.fluid_replicator.empty") : fluid.getHoverName(),
                    Component.translatable("screen.unendables.fluid_replicator.amount", fluid.isEmpty() ? "0" : "1,000", "1,000").withStyle(ChatFormatting.GRAY)),
                    Optional.empty(), mouseX, mouseY);
        } else super.extractTooltip(graphics, mouseX, mouseY);
    }

    private FluidResource displayedFluid() {
        FluidResource fluid = menu.getTemplate();
        return PerfectedFluidReplicatorBlockEntity.validTemplate(fluid) ? fluid : FluidResource.EMPTY;
    }

    @Override public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        super.extractBackground(graphics, mouseX, mouseY, delta);
        int x = leftPos, y = topPos;
        graphics.fill(x, y, x + imageWidth, y + imageHeight, 0xffc6c6c6);
        graphics.outline(x, y, imageWidth, imageHeight, 0xff373737);
        slotBackground(graphics, x + 54, y + 29);
        for (int row = 0; row < 3; row++) for (int col = 0; col < 9; col++) slotBackground(graphics, x + 8 + col * 18, y + 84 + row * 18);
        for (int col = 0; col < 9; col++) slotBackground(graphics, x + 8 + col * 18, y + 142);
        if (!menu.getSlot(0).hasItem()) {
            graphics.fakeItem(new ItemStack(Items.WATER_BUCKET), x + 54, y + 29);
            graphics.fill(x + 54, y + 29, x + 70, y + 45, 0x80c6c6c6);
        }
        graphics.fill(x + BAR_X - 1, y + BAR_Y - 1, x + BAR_X + BAR_WIDTH + 1, y + BAR_Y + BAR_HEIGHT + 1, 0xff555555);
        graphics.fill(x + BAR_X, y + BAR_Y, x + BAR_X + BAR_WIDTH, y + BAR_Y + BAR_HEIGHT, 0xff8b8b8b);
        FluidResource fluid = displayedFluid();
        if (!fluid.isEmpty()) {
            var model = minecraft.getModelManager().getFluidStateModelSet().get(fluid.getFluid().defaultFluidState());
            int tint = model.fluidTintSource() == null ? -1 : model.fluidTintSource().colorAsStack(fluid.toStack(PerfectedFluidReplicatorBlockEntity.TEMPLATE_CAPACITY));
            graphics.blitSprite(RenderPipelines.GUI_TEXTURED, model.stillMaterial().sprite(), x + BAR_X, y + BAR_Y, BAR_WIDTH, BAR_HEIGHT, tint);
        }
    }

    private static void slotBackground(GuiGraphicsExtractor graphics, int x, int y) {
        graphics.fill(x - 1, y - 1, x + 17, y + 17, 0xff8b8b8b);
        graphics.outline(x - 1, y - 1, 18, 18, 0xff555555);
    }
}
