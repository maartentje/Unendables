package be.maarten.unendables;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class UnendingFoodItem extends Item {
    public UnendingFoodItem(Item.Properties properties, FoodProperties food) {
        super(properties.stacksTo(1).food(food).component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true));
    }

    @Override public InteractionResult use(Level level, Player player, InteractionHand hand) {
        return AvailabilityConfig.isEnabled(this) ? super.use(level, player, hand) : InteractionResult.PASS;
    }

    @Override public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (!AvailabilityConfig.isEnabled(this)) return stack;
        int count = stack.getCount();
        try {
            super.finishUsingItem(stack, level, entity);
        } finally {
            stack.setCount(count);
        }
        return stack;
    }
}
