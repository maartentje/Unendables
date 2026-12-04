package be.maarten.unendables.client;

import be.maarten.unendables.AvailabilityConfig;
import be.maarten.unendables.ModuleItem;
import be.maarten.unendables.Unendables;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;

final class ModuleControllerTooltip {
    private static final int MAX_ENTRIES = 10;

    private ModuleControllerTooltip() {}

    static void add(ItemStack controller, List<Component> tooltip, boolean expanded) {
        ItemContainerContents contents = controller.getOrDefault(Unendables.MODULE_STORAGE.get(), ItemContainerContents.EMPTY);
        List<Component> entries = new ArrayList<>();
        int total = 0;
        int active = 0;
        for (var stored : contents.nonEmptyItems()) {
            if (!(stored.item().value() instanceof ModuleItem module)) continue;
            total++;
            boolean available = AvailabilityConfig.isEnabled(module);
            boolean enabled = ModuleItem.isActive(stored);
            if (available && enabled) active++;
            if (expanded && entries.size() < MAX_ENTRIES) {
                ChatFormatting color = !available ? ChatFormatting.GRAY : enabled ? ChatFormatting.GREEN : ChatFormatting.RED;
                Component title = module.effectTitle().copy().withStyle(color);
                entries.add(Component.translatable(available ? "tooltip.unendables.controller.entry" : "tooltip.unendables.controller.disabled_entry", title).withStyle(color));
            }
        }

        ChatFormatting countColor = total == 0 ? ChatFormatting.GRAY : active == 0 ? ChatFormatting.RED : ChatFormatting.GREEN;
        tooltip.add(Component.translatable("effect.unendables.unending_effects").withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.translatable("tooltip.unendables.controller.status", Component.literal(Integer.toString(active)).withStyle(countColor), total).withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.unendables.controller.description").withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
        if (!AvailabilityConfig.isEnabled(Unendables.MODULE_CONTROLLER))
            tooltip.add(Component.translatable("tooltip.unendables.controller.disabled").withStyle(ChatFormatting.GRAY));
        if (expanded) {
            tooltip.addAll(entries);
            if (total > MAX_ENTRIES) tooltip.add(Component.translatable("tooltip.unendables.controller.more", total - MAX_ENTRIES).withStyle(ChatFormatting.GRAY));
        } else {
            tooltip.add(Component.translatable("tooltip.unendables.controller.details", Component.translatable("tooltip.unendables.shift").withStyle(ChatFormatting.YELLOW)).withStyle(ChatFormatting.GRAY));
        }
    }
}
