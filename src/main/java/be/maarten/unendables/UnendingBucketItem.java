package be.maarten.unendables;

import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.neoforge.transfer.fluid.FluidUtil;
import net.neoforged.neoforge.transfer.transaction.Transaction;

public class UnendingBucketItem extends BucketItem {
    private final Fluid fluid;

    public UnendingBucketItem(Fluid fluid, Item.Properties properties) {
        super(fluid, properties.stacksTo(1).component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true));
        this.fluid = fluid;
    }

    @Override public InteractionResult useOn(UseOnContext context) {
        if (!AvailabilityConfig.isEnabled(this)) return InteractionResult.PASS;
        Player player = context.getPlayer();
        Level level = context.getLevel();
        if (player == null) return InteractionResult.PASS;
        BlockPos pos = context.getClickedPos();
        Direction face = context.getClickedFace();
        if (!level.mayInteract(player, pos) || !player.mayUseItemAt(pos.relative(face), face, context.getItemInHand())) return InteractionResult.FAIL;
        if (level.isClientSide()) {
            // Predict the transfer without mutating client inventories or tank contents.
            try (Transaction simulation = Transaction.openRoot()) {
                return FluidUtil.interactWithFluidHandler(player, context.getHand(), level, pos, face, simulation)
                        ? InteractionResult.SUCCESS : InteractionResult.PASS;
            }
        }
        return FluidUtil.interactWithFluidHandler(player, context.getHand(), level, pos, face, null)
                ? InteractionResult.SUCCESS : InteractionResult.PASS;
    }

    @Override public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (!AvailabilityConfig.isEnabled(this)) return InteractionResult.PASS;
        ItemStack stack = player.getItemInHand(hand);
        BlockHitResult hit = getPlayerPOVHitResult(level, player, ClipContext.Fluid.NONE);
        if (hit.getType() != HitResult.Type.BLOCK) return InteractionResult.PASS;
        BlockPos clickedPos = hit.getBlockPos();
        Direction face = hit.getDirection();
        BlockPos adjacentPos = clickedPos.relative(face);
        if (!level.mayInteract(player, clickedPos) || !player.mayUseItemAt(adjacentPos, face, stack)) return InteractionResult.FAIL;
        BlockState clicked = level.getBlockState(clickedPos);
        BlockPos placePos = fluid == Fluids.WATER && canBlockContainFluid(player, level, clickedPos, clicked) ? clickedPos : adjacentPos;
        if (!emptyContents(player, level, placePos, hit, stack)) return InteractionResult.FAIL;
        checkExtraContent(player, level, stack, placePos);
        if (player instanceof ServerPlayer serverPlayer) CriteriaTriggers.PLACED_BLOCK.trigger(serverPlayer, placePos, stack);
        player.awardStat(Stats.ITEM_USED.get(this));
        return InteractionResult.SUCCESS;
    }
}
