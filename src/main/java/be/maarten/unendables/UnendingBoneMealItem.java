package be.maarten.unendables;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BoneMealItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;

public class UnendingBoneMealItem extends BoneMealItem {
    public UnendingBoneMealItem(Item.Properties properties) {
        super(properties.stacksTo(1).component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true));
    }

    @Override public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        ItemStack stack = context.getItemInHand();
        if (player == null || !AvailabilityConfig.isEnabled(this) || player.getCooldowns().isOnCooldown(stack)) return InteractionResult.PASS;
        int count = stack.getCount();
        InteractionResult result;
        try {
            result = super.useOn(context);
        } finally {
            stack.setCount(count);
        }
        if (!context.getLevel().isClientSide() && result.consumesAction()) {
            int cooldown = ItemConfig.boneMealCooldown();
            if (cooldown > 0) player.getCooldowns().addCooldown(stack, cooldown);
        }
        return result;
    }
}
