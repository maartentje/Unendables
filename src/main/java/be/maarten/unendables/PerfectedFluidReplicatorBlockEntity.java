package be.maarten.unendables;

import java.util.Objects;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.util.ProblemReporter;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.ResourceHandlerUtil;
import net.neoforged.neoforge.transfer.TransferPreconditions;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.fluid.FluidUtil;
import net.neoforged.neoforge.transfer.transaction.SnapshotJournal;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

public class PerfectedFluidReplicatorBlockEntity extends BlockEntity implements MenuProvider {
    public static final TagKey<Fluid> ALLOWED_FLUIDS = TagKey.create(Registries.FLUID,
            Identifier.fromNamespaceAndPath(Unendables.MODID, "perfected_fluid_replicator_fluids"));
    public static final int TEMPLATE_CAPACITY = FluidType.BUCKET_VOLUME;
    private static final int INPUT = 0;
    private static final int OUTPUT = 1;

    private FluidResource template = FluidResource.EMPTY;
    private int outputAmount;
    private final FluidHandler fluidHandler = new FluidHandler();
    public final ResourceHandler<FluidResource> fluids = fluidHandler;
    public final SimpleContainer container = new SimpleContainer(1) {
        @Override public int getMaxStackSize() { return 1; }
        @Override public void setChanged() {
            super.setChanged();
            PerfectedFluidReplicatorBlockEntity.this.setChanged();
            if (level != null && !level.isClientSide() && !hasTemplate()) {
                FluidResource resource = containerFluid(getItem(0));
                if (validTemplate(resource)) configureTemplate(resource);
            }
        }
    };

    public PerfectedFluidReplicatorBlockEntity(BlockPos pos, BlockState state) {
        super(Unendables.PERFECTED_FLUID_REPLICATOR_ENTITY.get(), pos, state);
    }

    public static boolean validTemplate(FluidResource resource) {
        return !resource.isEmpty() && resource.typeHolder().is(ALLOWED_FLUIDS);
    }

    public boolean hasTemplate() { return !template.isEmpty(); }
    public FluidResource getTemplate() { return template; }
    public int getTemplateAmount() { return hasTemplate() ? TEMPLATE_CAPACITY : 0; }

    public static FluidResource containerFluid(ItemStack stack) {
        return stack.isEmpty() ? FluidResource.EMPTY : FluidResource.of(FluidUtil.getFirstStackContained(stack.copyWithCount(1)));
    }

    public boolean acceptsContainer(ItemStack stack) {
        FluidResource resource = containerFluid(stack);
        return AvailabilityConfig.isEnabled(Unendables.PERFECTED_FLUID_REPLICATOR_ITEM)
                && validTemplate(resource) && (!hasTemplate() || template.equals(resource));
    }

    @Override public Component getDisplayName() { return Component.translatable("block.unendables.perfected_fluid_replicator"); }
    @Override public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
        return new PerfectedFluidReplicatorMenu(id, inventory, this);
    }

    private boolean available() {
        return level != null && !level.isClientSide() && !isRemoved()
                && AvailabilityConfig.isEnabled(Unendables.PERFECTED_FLUID_REPLICATOR_ITEM);
    }

    private boolean canOperate() { return available() && validTemplate(template); }

    /** Select a template without consuming fluid, for future server-side container interactions. */
    public boolean configureTemplate(FluidResource resource) {
        if (!available() || hasTemplate() || !validTemplate(resource) || fluidHandler.isInTransaction()) return false;
        template = resource;
        outputAmount = 0;
        templateChanged();
        return true;
    }

    /** Clear both the selection and its generated output. */
    public void clearTemplate() {
        if (level == null || level.isClientSide() || isRemoved() || fluidHandler.isInTransaction() || (!hasTemplate() && outputAmount == 0)) return;
        template = FluidResource.EMPTY;
        outputAmount = 0;
        templateChanged();
    }

    private void templateChanged() {
        setChanged();
        if (level != null && !level.isClientSide() && !isRemoved()) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    private int accessibleOutput() {
        return canOperate() ? Math.min(outputAmount, EnergyConfig.fluidReplicatorBufferCapacity()) : 0;
    }

    public static void tick(Level level, BlockPos pos, BlockState state, PerfectedFluidReplicatorBlockEntity machine) {
        int capacity = EnergyConfig.fluidReplicatorBufferCapacity();
        if (machine.outputAmount > capacity) {
            machine.outputAmount = capacity;
            machine.setChanged();
        }
        if (!machine.canOperate()) return;
        int generated = Math.min(EnergyConfig.fluidReplicatorOutput(), capacity - machine.outputAmount);
        if (generated > 0) {
            machine.outputAmount += generated;
            machine.setChanged();
        }
        if (machine.outputAmount == 0) return;
        Direction[] directions = Direction.values();
        int start = (int) Math.floorMod(level.getGameTime() + pos.asLong(), (long) directions.length);
        for (int i = 0; i < directions.length && machine.accessibleOutput() > 0; i++) {
            Direction direction = directions[(start + i) % directions.length];
            BlockPos neighbor = pos.relative(direction);
            if (!level.hasChunkAt(neighbor)) continue;
            ResourceHandler<FluidResource> target = level.getCapability(Capabilities.Fluid.BLOCK, neighbor, direction.getOpposite());
            if (target != null) ResourceHandlerUtil.move(machine.fluids, target, resource -> true, Integer.MAX_VALUE, null);
        }
    }

    private record FluidSnapshot(FluidResource template, int outputAmount) {}

    private final class FluidHandler extends SnapshotJournal<FluidSnapshot> implements ResourceHandler<FluidResource> {
        @Override protected FluidSnapshot createSnapshot() { return new FluidSnapshot(template, outputAmount); }
        @Override protected void revertToSnapshot(FluidSnapshot snapshot) {
            template = snapshot.template();
            outputAmount = snapshot.outputAmount();
        }
        @Override protected void onRootCommit(FluidSnapshot original) {
            if (!original.template().equals(template)) templateChanged();
            else if (original.outputAmount() != outputAmount) setChanged();
        }
        @Override public int size() { return 2; }
        @Override public FluidResource getResource(int index) {
            Objects.checkIndex(index, size());
            return index == OUTPUT && accessibleOutput() > 0 ? template : FluidResource.EMPTY;
        }
        @Override public long getAmountAsLong(int index) {
            Objects.checkIndex(index, size());
            return index == OUTPUT ? accessibleOutput() : 0;
        }
        @Override public long getCapacityAsLong(int index, FluidResource resource) {
            Objects.checkIndex(index, size());
            if (!available()) return 0;
            if (index == INPUT) return !hasTemplate() && (resource.isEmpty() || validTemplate(resource)) ? TEMPLATE_CAPACITY : 0;
            return resource.isEmpty() || (validTemplate(resource) && resource.equals(template)) ? EnergyConfig.fluidReplicatorBufferCapacity() : 0;
        }
        @Override public boolean isValid(int index, FluidResource resource) {
            Objects.checkIndex(index, size());
            TransferPreconditions.checkNonEmpty(resource);
            return available() && validTemplate(resource) && (index == INPUT ? !hasTemplate() : resource.equals(template));
        }
        @Override public int insert(int index, FluidResource resource, int amount, TransactionContext transaction) {
            Objects.checkIndex(index, size());
            TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
            if (index != INPUT || amount == 0 || !isValid(index, resource)) return 0;
            updateSnapshots(transaction);
            template = resource;
            outputAmount = 0;
            return Math.min(amount, TEMPLATE_CAPACITY);
        }
        @Override public int extract(int index, FluidResource resource, int amount, TransactionContext transaction) {
            Objects.checkIndex(index, size());
            TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
            if (index != OUTPUT || !resource.equals(template)) return 0;
            int extracted = Math.min(amount, accessibleOutput());
            if (extracted > 0) {
                updateSnapshots(transaction);
                outputAmount = Math.min(outputAmount, EnergyConfig.fluidReplicatorBufferCapacity()) - extracted;
            }
            return extracted;
        }
    }

    @Override protected void saveAdditional(ValueOutput out) {
        super.saveAdditional(out);
        out.store("template", FluidResource.OPTIONAL_CODEC, template);
        out.store("container", ItemStack.OPTIONAL_CODEC, container.getItem(0));
        out.store("output", FluidStack.OPTIONAL_CODEC, template.toStack(Math.min(outputAmount, EnergyConfig.fluidReplicatorBufferCapacity())));
    }

    @Override protected void loadAdditional(ValueInput in) {
        super.loadAdditional(in);
        template = in.read("template", FluidResource.OPTIONAL_CODEC).orElse(FluidResource.EMPTY);
        container.setItem(0, in.read("container", ItemStack.OPTIONAL_CODEC).orElse(ItemStack.EMPTY));
        FluidStack saved = in.read("output", FluidStack.OPTIONAL_CODEC).orElse(FluidStack.EMPTY);
        outputAmount = !template.isEmpty() && template.matches(saved)
                ? Math.min(saved.getAmount(), EnergyConfig.fluidReplicatorBufferCapacity()) : 0;
    }

    @Override public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        TagValueOutput out = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, registries);
        out.store("template", FluidResource.OPTIONAL_CODEC, template);
        return out.buildResult();
    }
    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }
    @Override public void handleUpdateTag(ValueInput in) { template = in.read("template", FluidResource.OPTIONAL_CODEC).orElse(FluidResource.EMPTY); }
    @Override public void onDataPacket(Connection connection, ValueInput in) { handleUpdateTag(in); }
    @Override public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        if (level != null && !level.isClientSide()) Containers.dropContents(level, pos, container);
        super.preRemoveSideEffects(pos, state);
    }
}
