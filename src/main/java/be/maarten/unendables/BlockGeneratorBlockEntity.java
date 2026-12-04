package be.maarten.unendables;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.ResourceHandlerUtil;
import net.neoforged.neoforge.transfer.TransferPreconditions;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import org.jspecify.annotations.Nullable;

public class BlockGeneratorBlockEntity extends BlockEntity implements MenuProvider {
    public static final TagKey<Item> BASIC = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(Unendables.MODID, "stabilized_replicator_items"));
    public static final TagKey<Item> ADVANCED = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(Unendables.MODID, "perfected_replicator_items"));
    private ItemStack previousTemplate = ItemStack.EMPTY;
    public final SimpleContainer template = new SimpleContainer(1) {
        @Override public int getMaxStackSize() { return 1; }
        @Override public void setChanged() {
            super.setChanged();
            ItemStack current = getItem(0);
            if (!ItemStack.matches(previousTemplate, current)) {
                previousTemplate = current.copy();
                output.set(0, ItemResource.EMPTY, 0);
                BlockGeneratorBlockEntity.this.setChanged();
                if (level != null && !level.isClientSide()) {
                    level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
                }
            }
        }
    };
    public final ItemStacksResourceHandler output = new ItemStacksResourceHandler(1) {
        @Override public int insert(int index, ItemResource resource, int amount, TransactionContext tx) {
            java.util.Objects.checkIndex(index, 1);
            TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
            return 0;
        }
        @Override public int extract(int index, ItemResource resource, int amount, TransactionContext tx) {
            if (!canOperate()) {
                java.util.Objects.checkIndex(index, 1);
                TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
                return 0;
            }
            return super.extract(index, resource, amount, tx);
        }
        @Override protected void onContentsChanged(int index, ItemStack previous) { BlockGeneratorBlockEntity.this.setChanged(); }
    };

    public BlockGeneratorBlockEntity(BlockPos pos, BlockState state) { super(Unendables.STABILIZED_REPLICATOR_ENTITY.get(), pos, state); }

    public boolean isPerfected() { return getBlockState().is(Unendables.PERFECTED_REPLICATOR.get()); }
    public static boolean validTemplate(ItemStack stack, boolean perfected) { return !stack.isEmpty() && (stack.is(BASIC) || (perfected && stack.is(ADVANCED))); }
    @Override public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        TagValueOutput out = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, registries);
        out.store("template", ItemStack.OPTIONAL_CODEC, template.getItem(0));
        return out.buildResult();
    }
    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }
    @Override public void handleUpdateTag(ValueInput in) {
        template.setItem(0, in.read("template", ItemStack.OPTIONAL_CODEC).orElse(ItemStack.EMPTY));
    }
    @Override public void onDataPacket(net.minecraft.network.Connection connection, ValueInput in) { handleUpdateTag(in); }
    private boolean canOperate() { return level != null && !level.isClientSide() && !isRemoved() && AvailabilityConfig.isEnabled(isPerfected() ? Unendables.PERFECTED_REPLICATOR_ITEM : Unendables.STABILIZED_REPLICATOR_ITEM) && validTemplate(template.getItem(0), isPerfected()); }
    @Override public Component getDisplayName() { return Component.translatable(isPerfected() ? "block.unendables.perfected_replicator" : "block.unendables.stabilized_replicator"); }
    @Override public @Nullable AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) { return new BlockGeneratorMenu(id, inventory, template, this); }

    public static void tick(Level level, BlockPos pos, BlockState state, BlockGeneratorBlockEntity generator) {
        if (!generator.canOperate()) return;
        int interval = EnergyConfig.replicatorInterval(generator.isPerfected());
        if (Math.floorMod(level.getGameTime() + pos.asLong(), (long) interval) != 0) return;
        ItemStack template = generator.template.getItem(0);
        // Replicate the item type, not custom data such as inventories or stored energy.
        ItemStack generatedStack = new ItemStack(template.getItem());
        ItemResource resource = ItemResource.of(generatedStack);
        int stored = generator.output.getAmountAsInt(0);
        int generated = Math.min(EnergyConfig.replicatorItems(generator.isPerfected()), generatedStack.getMaxStackSize() - stored);
        if (generated > 0) generator.output.set(0, resource, stored + generated);
        Direction[] directions = Direction.values();
        int start = (int) Math.floorMod(level.getGameTime() / interval + pos.asLong(), (long) directions.length);
        for (int i = 0; i < directions.length && generator.output.getAmountAsInt(0) > 0; i++) {
            Direction direction = directions[(start + i) % directions.length];
            BlockPos neighbor = pos.relative(direction);
            if (!level.hasChunkAt(neighbor)) continue;
            ResourceHandler<ItemResource> target = level.getCapability(Capabilities.Item.BLOCK, neighbor, direction.getOpposite());
            if (target != null) ResourceHandlerUtil.moveFirst(generator.output, target, item -> true, Integer.MAX_VALUE, null);
        }
    }

    @Override protected void saveAdditional(ValueOutput out) {
        super.saveAdditional(out);
        out.store("template", ItemStack.OPTIONAL_CODEC, template.getItem(0));
        out.store("output", ItemStack.OPTIONAL_CODEC, output.getResource(0).toStack(output.getAmountAsInt(0)));
    }
    @Override protected void loadAdditional(ValueInput in) {
        super.loadAdditional(in);
        template.setItem(0, in.read("template", ItemStack.OPTIONAL_CODEC).orElse(ItemStack.EMPTY));
        ItemStack saved = in.read("output", ItemStack.OPTIONAL_CODEC).orElse(ItemStack.EMPTY);
        ItemStack selected = template.getItem(0);
        if (!saved.isEmpty() && !selected.isEmpty()) {
            ItemStack generatedStack = new ItemStack(selected.getItem());
            if (ItemStack.isSameItemSameComponents(saved, generatedStack)) {
                output.set(0, ItemResource.of(generatedStack), Math.min(saved.getCount(), generatedStack.getMaxStackSize()));
            }
        }
    }
    @Override public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        if (level != null && !level.isClientSide()) Containers.dropContents(level, pos, template);
        super.preRemoveSideEffects(pos, state);
    }
}
