package be.maarten.unendables;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.EnderpearlItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityTeleportEvent;

@EventBusSubscriber(modid = Unendables.MODID)
public class UnendingEnderPearlItem extends EnderpearlItem {
    public UnendingEnderPearlItem(Item.Properties properties) {
        super(properties.stacksTo(1).useCooldown(1.0F).component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true));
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

    @SubscribeEvent
    public static void onPearlTeleport(EntityTeleportEvent.EnderPearl event) {
        if (AvailabilityConfig.isEnabled(Unendables.UNENDING_ENDER_PEARL)
                && event.getPearlEntity().getItem().is(Unendables.UNENDING_ENDER_PEARL.get())) {
            event.setAttackDamage(0.0F);
        }
    }
}
