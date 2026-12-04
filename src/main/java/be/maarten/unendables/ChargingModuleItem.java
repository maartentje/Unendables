package be.maarten.unendables;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

public class ChargingModuleItem extends ModuleItem {
    public ChargingModuleItem(Properties properties) {
        super(properties, "tooltip.unendables.charging.effect", "tooltip.unendables.charging.description");
    }

    @Override public void addModuleTooltip(ItemStack stack, List<Component> tooltip) {
        super.addModuleTooltip(stack, tooltip);
        tooltip.add(Component.translatable("tooltip.unendables.charging.output", ItemConfig.chargingOutput()).withStyle(ChatFormatting.GRAY));
    }
}
