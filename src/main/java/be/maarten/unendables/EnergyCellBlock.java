package be.maarten.unendables;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

@EventBusSubscriber(modid = Unendables.MODID)
public abstract class EnergyCellBlock extends BaseEntityBlock {
    protected EnergyCellBlock(Properties properties) { super(properties); }

    @SubscribeEvent
    public static void onRightClick(PlayerInteractEvent.RightClickBlock event) {
        Level level = event.getLevel();
        if (event.getHand() != InteractionHand.MAIN_HAND || event.getEntity().isShiftKeyDown()
                || !(level.getBlockState(event.getPos()).getBlock() instanceof EnergyCellBlock)) return;
        if (!level.isClientSide() && level.getBlockEntity(event.getPos()) instanceof EnergyOutputProvider cell) {
            int output = cell.currentOutput();
            event.getEntity().sendOverlayMessage(Component.translatable("message.unendables.current_output", output)
                    .withStyle(output > 0 ? ChatFormatting.GREEN : ChatFormatting.RED));
        }
        event.setCancellationResult(InteractionResult.SUCCESS);
        event.setCanceled(true);
    }
}
