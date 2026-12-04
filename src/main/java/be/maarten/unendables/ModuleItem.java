package be.maarten.unendables;

import java.util.List;
import java.util.function.IntSupplier;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class ModuleItem extends Item {
    private final String effectKey;
    private final String descriptionKey;
    private final IntSupplier effectLevel;

    public ModuleItem(Properties properties, String effectKey, String descriptionKey) {
        this(properties, effectKey, descriptionKey, null);
    }

    public ModuleItem(Properties properties, String effectKey, String descriptionKey, IntSupplier effectLevel) {
        super(properties.stacksTo(1));
        this.effectKey = effectKey;
        this.descriptionKey = descriptionKey;
        this.effectLevel = effectLevel;
    }

    public void addModuleTooltip(ItemStack stack, List<Component> tooltip) {
        tooltip.add(effectTitle());
        tooltip.add(Component.translatable("tooltip.unendables.module_status", status(stack)).withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable(descriptionKey()).withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
    }

    protected String descriptionKey() { return descriptionKey; }

    public Component effectTitle() {
        var title = Component.translatable(effectKey);
        if (effectLevel != null) title.append(" ").append(Component.translatable("enchantment.level." + effectLevel.getAsInt()));
        return title.withStyle(ChatFormatting.AQUA);
    }

    public static boolean isActive(ItemInstance stack) { return !stack.has(Unendables.MODULE_INACTIVE.get()); }

    public static boolean isActive(ItemStack stack) { return isActive((ItemInstance) stack); }

    public static void setActive(ItemStack stack, boolean active) {
        if (active) stack.remove(Unendables.MODULE_INACTIVE.get());
        else stack.set(Unendables.MODULE_INACTIVE.get(), true);
    }

    public static Component status(ItemStack stack) {
        boolean active = isActive(stack);
        return Component.translatable(active ? "unendables.module.active" : "unendables.module.inactive")
                .withStyle(active ? ChatFormatting.GREEN : ChatFormatting.RED);
    }

    @Override public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (!player.isShiftKeyDown()) return InteractionResult.PASS;
        if (!level.isClientSide()) {
            ItemStack stack = player.getItemInHand(hand);
            setActive(stack, !isActive(stack));
            if (player instanceof net.minecraft.server.level.ServerPlayer serverPlayer)
                serverPlayer.sendOverlayMessage(Component.translatable("message.unendables.module_status", stack.getHoverName(), status(stack)));
        }
        return InteractionResult.SUCCESS;
    }
}
