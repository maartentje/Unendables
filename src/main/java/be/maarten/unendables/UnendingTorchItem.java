package be.maarten.unendables;

import java.util.Map;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.StandingAndWallBlockItem;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Block;

public class UnendingTorchItem extends StandingAndWallBlockItem {
    public UnendingTorchItem(Item.Properties properties) {
        super(Unendables.UNENDING_TORCH_BLOCK.get(), Unendables.UNENDING_WALL_TORCH.get(), Direction.DOWN,
                properties.stacksTo(1).component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true));
    }

    @Override public InteractionResult useOn(UseOnContext context) {
        if (!AvailabilityConfig.isEnabled(this)) return InteractionResult.PASS;
        ItemStack stack = context.getItemInHand();
        int count = stack.getCount();
        try {
            return super.useOn(context);
        } finally {
            stack.setCount(count);
        }
    }

    // The placed blocks have no separately obtainable block item.
    @Override public void registerBlocks(Map<Block, Item> map, Item item) {}
}
