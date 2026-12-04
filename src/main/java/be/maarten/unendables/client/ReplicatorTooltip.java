package be.maarten.unendables.client;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

public final class ReplicatorTooltip {
    private ReplicatorTooltip() {}

    public static void addAcceptedTags(List<Component> tooltip, boolean perfected) {
        tooltip.add(Component.translatable("tooltip.unendables.replicator.template_hint").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.unendables.replicator.basic_tag").withStyle(ChatFormatting.LIGHT_PURPLE));
        if (perfected) tooltip.add(Component.translatable("tooltip.unendables.replicator.advanced_tag").withStyle(ChatFormatting.LIGHT_PURPLE));
    }

    public static void addAcceptedFluidTag(List<Component> tooltip) {
        tooltip.add(Component.translatable("tooltip.unendables.fluid_replicator.template_hint").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.unendables.fluid_replicator.tag").withStyle(ChatFormatting.LIGHT_PURPLE));
    }
}
