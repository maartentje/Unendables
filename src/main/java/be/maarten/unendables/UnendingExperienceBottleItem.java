package be.maarten.unendables;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ExperienceBottleItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class UnendingExperienceBottleItem extends ExperienceBottleItem {
    public UnendingExperienceBottleItem(Item.Properties properties) {
        super(properties.stacksTo(1).component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true));
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!AvailabilityConfig.isEnabled(this)) return InteractionResult.PASS;
        int count = stack.getCount();
        try {
            return super.use(level, player, hand);
        } finally {
            stack.setCount(count);
        }
    }
}
