package be.maarten.unendables;

import java.util.Objects;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.TransferPreconditions;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

/** An inexhaustible, extraction-only bucket; extraction never changes the accessed item. */
final class UnendingBucketFluidHandler implements ResourceHandler<FluidResource> {
    private final ItemAccess access;
    private final Item item;
    private final Fluid fluid;

    UnendingBucketFluidHandler(ItemAccess access, Item item, Fluid fluid) {
        this.access = access;
        this.item = item;
        this.fluid = fluid;
    }

    private boolean available() {
        return access.getAmount() > 0 && access.getResource().is(item) && AvailabilityConfig.isEnabled(item);
    }

    @Override public int size() { return 1; }
    @Override public FluidResource getResource(int index) {
        Objects.checkIndex(index, 1);
        return available() ? FluidResource.of(fluid) : FluidResource.EMPTY;
    }
    @Override public long getAmountAsLong(int index) {
        Objects.checkIndex(index, 1);
        return available() ? FluidType.BUCKET_VOLUME : 0;
    }
    @Override public long getCapacityAsLong(int index, FluidResource resource) {
        Objects.checkIndex(index, 1);
        return available() && (resource.isEmpty() || resource.equals(FluidResource.of(fluid))) ? FluidType.BUCKET_VOLUME : 0;
    }
    @Override public boolean isValid(int index, FluidResource resource) {
        Objects.checkIndex(index, 1);
        TransferPreconditions.checkNonEmpty(resource);
        return available() && resource.equals(FluidResource.of(fluid));
    }
    @Override public int insert(int index, FluidResource resource, int amount, TransactionContext transaction) {
        Objects.checkIndex(index, 1);
        TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
        return 0;
    }
    @Override public int extract(int index, FluidResource resource, int amount, TransactionContext transaction) {
        Objects.checkIndex(index, 1);
        TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
        return available() && resource.equals(FluidResource.of(fluid)) ? Math.min(amount, FluidType.BUCKET_VOLUME) : 0;
    }
}
