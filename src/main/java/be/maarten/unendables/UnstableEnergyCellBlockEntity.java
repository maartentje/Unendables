package be.maarten.unendables;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.TransferPreconditions;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.transaction.SnapshotJournal;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

public class UnstableEnergyCellBlockEntity extends BlockEntity implements EnergyOutputProvider {
    private static final int TICKS_PER_SECOND = 20;
    private final boolean stabilized;
    private double heat;
    private int cooldownTicks;
    private int output;
    private int intervalTicks;
    private long budgetTick = Long.MIN_VALUE;
    private long lastExtractionTick = Long.MIN_VALUE;
    private int used;
    private final EnergyCellEffects overheatEffects = new EnergyCellEffects();
    private boolean restoredOverheated;

    private final SnapshotJournal<Integer> journal = new SnapshotJournal<>() {
        @Override protected Integer createSnapshot() { return used; }
        @Override protected void revertToSnapshot(Integer snapshot) { used = snapshot; }
        @Override protected void onRootCommit(Integer before) {
            int extracted = used - before;
            if (extracted <= 0) return;
            heat = Math.min(1.0, heat + (double) extracted / maximumOutput() / (overheatTime() * TICKS_PER_SECOND));
            lastExtractionTick = level.getGameTime();
            if (heat >= 1.0 - 1.0e-12) {
                heat = 1.0;
                cooldownTicks = cooldown() * TICKS_PER_SECOND;
                intervalTicks = 0;
                overheatEffects.update(level, worldPosition, true, enabled(), effectInterval(), false);
                BlockState state = getBlockState();
                if (state.getValue(UnstableEnergyCellBlock.ACTIVE)) {
                    level.setBlock(worldPosition, state.setValue(UnstableEnergyCellBlock.ACTIVE, false), 3);
                }
            }
            setChanged();
        }
    };

    public final EnergyHandler energy = new EnergyHandler() {
        @Override public long getAmountAsLong() { return available(); }
        @Override public long getCapacityAsLong() { return maximumOutput(); }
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

    public UnstableEnergyCellBlockEntity(BlockPos pos, BlockState state) {
        this(Unendables.UNSTABLE_ENERGY_CELL_ENTITY.get(), pos, state, false);
    }

    protected UnstableEnergyCellBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, boolean stabilized) {
        super(type, pos, state);
        this.stabilized = stabilized;
    }

    private int maximumOutput() { return stabilized ? EnergyConfig.stabilizedMax() : EnergyConfig.unstableMax(); }
    private int minimumOutput() { return stabilized ? EnergyConfig.stabilizedMin() : EnergyConfig.unstableMin(); }
    private int minimumInterval() { return stabilized ? EnergyConfig.stabilizedIntervalMin() : EnergyConfig.intervalMin(); }
    private int maximumInterval() { return stabilized ? EnergyConfig.stabilizedIntervalMax() : EnergyConfig.intervalMax(); }
    private int overheatTime() { return stabilized ? EnergyConfig.stabilizedOverheatTime() : EnergyConfig.overheatTime(); }
    private int cooldown() { return stabilized ? EnergyConfig.stabilizedCooldown() : EnergyConfig.cooldown(); }
    private int effectInterval() { return stabilized ? EnergyConfig.stabilizedOverheatEffectInterval() : EnergyConfig.overheatEffectInterval(); }

    private boolean enabled() {
        return level != null && !level.isClientSide() && !isRemoved() && AvailabilityConfig.isEnabled(stabilized ? Unendables.STABILIZED_ENERGY_CELL_ITEM : Unendables.UNSTABLE_ENERGY_CELL_ITEM);
    }

    private void selectInterval() {
        int min = minimumOutput();
        int max = maximumOutput();
        output = min + level.getRandom().nextInt(max - min + 1);
        int minSeconds = minimumInterval();
        int maxSeconds = maximumInterval();
        intervalTicks = (minSeconds + level.getRandom().nextInt(maxSeconds - minSeconds + 1)) * TICKS_PER_SECOND;
        setChanged();
    }

    private int available() {
        if (!enabled() || cooldownTicks > 0) return 0;
        long tick = level.getGameTime();
        if (tick != budgetTick) {
            budgetTick = tick;
            used = 0;
            if (intervalTicks <= 0) selectInterval();
        }
        return Math.max(0, Math.min(output, maximumOutput()) - used);
    }

    @Override public int currentOutput() {
        return enabled() && cooldownTicks == 0 ? Math.min(output, maximumOutput()) : 0;
    }

    public static void tick(Level level, BlockPos pos, BlockState state, UnstableEnergyCellBlockEntity cell) {
        if (cell.cooldownTicks > 0) {
            if (cell.lastExtractionTick != level.getGameTime()) {
                cell.heat = Math.max(0, cell.heat - 1.0 / (cell.cooldown() * TICKS_PER_SECOND));
                if (--cell.cooldownTicks == 0) { cell.heat = 0; cell.intervalTicks = 0; }
                cell.setChanged();
            }
        } else if (cell.lastExtractionTick != level.getGameTime() && cell.lastExtractionTick != level.getGameTime() - 1 && cell.heat > 0) {
            cell.heat = Math.max(0, cell.heat - 1.0 / (cell.cooldown() * TICKS_PER_SECOND));
            cell.setChanged();
        }

        cell.overheatEffects.update(level, pos, cell.cooldownTicks > 0, cell.enabled(), cell.effectInterval(), cell.restoredOverheated);
        cell.restoredOverheated = false;

        if (cell.enabled() && cell.cooldownTicks == 0) cell.available();
        boolean lit = cell.enabled() && cell.cooldownTicks == 0 && cell.output > 0;
        if (state.getValue(UnstableEnergyCellBlock.ACTIVE) != lit) level.setBlock(pos, state.setValue(UnstableEnergyCellBlock.ACTIVE, lit), 3);
        if (lit) {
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
        if (cell.enabled() && cell.cooldownTicks == 0 && cell.intervalTicks > 0) {
            cell.intervalTicks--;
            cell.setChanged();
        }
    }

    @Override protected void saveAdditional(ValueOutput out) {
        super.saveAdditional(out);
        out.putDouble("heat", heat);
        out.putInt("cooldown", cooldownTicks);
        out.putInt("output", output);
        out.putInt("interval", intervalTicks);
    }

    @Override protected void loadAdditional(ValueInput in) {
        super.loadAdditional(in);
        double savedHeat = in.getDoubleOr("heat", 0);
        heat = Double.isFinite(savedHeat) ? Math.clamp(savedHeat, 0, 1) : 0;
        cooldownTicks = Math.clamp(in.getIntOr("cooldown", 0), 0, 20000000);
        restoredOverheated = cooldownTicks > 0;
        output = Math.clamp(in.getIntOr("output", 0), 0, 1000000000);
        intervalTicks = Math.clamp(in.getIntOr("interval", 0), 0, 20000000);
    }
}
