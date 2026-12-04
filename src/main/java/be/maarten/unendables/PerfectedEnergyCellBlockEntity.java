package be.maarten.unendables;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.TransferPreconditions;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.transaction.SnapshotJournal;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

public class PerfectedEnergyCellBlockEntity extends BlockEntity implements EnergyOutputProvider {
    private long budgetTick = Long.MIN_VALUE;
    private int used;
    private final SnapshotJournal<Integer> journal = new SnapshotJournal<>() {
        @Override protected Integer createSnapshot() { return used; }
        @Override protected void revertToSnapshot(Integer snapshot) { used = snapshot; }
    };

    public final EnergyHandler energy = new EnergyHandler() {
        @Override public long getAmountAsLong() { return available(); }
        @Override public long getCapacityAsLong() { return EnergyConfig.perfectedOutput(); }
        @Override public int insert(int amount, TransactionContext transaction) { TransferPreconditions.checkNonNegative(amount); return 0; }
        @Override public int extract(int amount, TransactionContext transaction) {
            TransferPreconditions.checkNonNegative(amount);
            int extracted = Math.min(amount, available());
            if (extracted > 0) {
                journal.updateSnapshots(transaction);
                used += extracted;
            }
            return extracted;
        }
    };

    public PerfectedEnergyCellBlockEntity(BlockPos pos, BlockState state) {
        super(Unendables.PERFECTED_ENERGY_CELL_ENTITY.get(), pos, state);
    }

    @Override public int currentOutput() {
        return level != null && !level.isClientSide() && !isRemoved() && AvailabilityConfig.isEnabled(Unendables.PERFECTED_ENERGY_CELL_ITEM)
                ? EnergyConfig.perfectedOutput() : 0;
    }

    private int available() {
        int output = currentOutput();
        if (output == 0) return 0;
        long tick = level.getGameTime();
        if (budgetTick != tick) { budgetTick = tick; used = 0; }
        return Math.max(0, output - used);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, PerfectedEnergyCellBlockEntity cell) {
        boolean active = cell.currentOutput() > 0;
        if (state.getValue(PerfectedEnergyCellBlock.ACTIVE) != active) {
            level.setBlock(pos, state.setValue(PerfectedEnergyCellBlock.ACTIVE, active), 3);
        }
        if (!active) return;
        for (Direction direction : Direction.values()) {
            int available = cell.available();
            if (available == 0) break;
            BlockPos neighbor = pos.relative(direction);
            if (!level.hasChunkAt(neighbor)) continue;
            EnergyHandler receiver = level.getCapability(Capabilities.Energy.BLOCK, neighbor, direction.getOpposite());
            if (receiver == null) continue;
            try (Transaction transaction = Transaction.openRoot()) {
                int inserted = receiver.insert(available, transaction);
                if (inserted > 0 && cell.energy.extract(inserted, transaction) == inserted) transaction.commit();
            }
        }
    }
}
