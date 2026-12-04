package be.maarten.unendables;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.ChunkEvent;
import net.neoforged.neoforge.transfer.TransferPreconditions;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.transaction.SnapshotJournal;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

@EventBusSubscriber(modid = Unendables.MODID)
public class ProximityEnergyCellBlockEntity extends BlockEntity implements EnergyOutputProvider {
    // Values contain only positions, so they do not keep an unloaded level alive.
    private static final Map<Level, Set<BlockPos>> LOADED_CELLS = new WeakHashMap<>();
    private static final Map<Level, Map<BlockPos, Long>> CHUNK_LOAD_GENERATIONS = new WeakHashMap<>();
    private static long chunkLoadGeneration;
    private long budgetTick = Long.MIN_VALUE;
    private int used;
    private final EnergyCellEffects interferenceEffects = new EnergyCellEffects();
    private boolean restored;
    private boolean effectsInitialized;
    private long observedChunkLoadGeneration;

    @SubscribeEvent
    public static void onChunkLoad(ChunkEvent.Load event) {
        if (!(event.getLevel() instanceof Level level) || level.isClientSide()) return;
        // Inspect the chunk itself: the load event fires before it is safe to query the level.
        for (BlockPos pos : event.getChunk().getBlockEntitiesPos()) {
            if (event.getChunk().getBlockState(pos).is(Unendables.PROXIMITY_ENERGY_CELL.get())) {
                LOADED_CELLS.computeIfAbsent(level, key -> new HashSet<>()).add(pos.immutable());
                CHUNK_LOAD_GENERATIONS.computeIfAbsent(level, key -> new java.util.HashMap<>()).put(pos.immutable(), ++chunkLoadGeneration);
            }
        }
    }

    @SubscribeEvent
    public static void onChunkUnload(ChunkEvent.Unload event) {
        if (!(event.getLevel() instanceof Level level) || level.isClientSide()) return;
        Set<BlockPos> cells = LOADED_CELLS.get(level);
        if (cells == null) return;
        int x = event.getChunk().getPos().x();
        int z = event.getChunk().getPos().z();
        cells.removeIf(pos -> (pos.getX() >> 4) == x && (pos.getZ() >> 4) == z);
        if (cells.isEmpty()) LOADED_CELLS.remove(level);
        Map<BlockPos, Long> times = CHUNK_LOAD_GENERATIONS.get(level);
        if (times != null) {
            times.keySet().removeIf(pos -> (pos.getX() >> 4) == x && (pos.getZ() >> 4) == z);
            if (times.isEmpty()) CHUNK_LOAD_GENERATIONS.remove(level);
        }
    }
    private final SnapshotJournal<Integer> journal = new SnapshotJournal<>() {
        @Override protected Integer createSnapshot() { return used; }
        @Override protected void revertToSnapshot(Integer snapshot) { used = snapshot; }
    };
    public final EnergyHandler energy = new EnergyHandler() {
        @Override public long getAmountAsLong() { return available(); }
        @Override public long getCapacityAsLong() { return EnergyConfig.output(); }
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

    public ProximityEnergyCellBlockEntity(BlockPos pos, BlockState state) {
        super(Unendables.PROXIMITY_ENERGY_CELL_ENTITY.get(), pos, state);
    }

    @Override public void onLoad() {
        super.onLoad();
        if (level != null && !level.isClientSide()) LOADED_CELLS.computeIfAbsent(level, key -> new HashSet<>()).add(worldPosition.immutable());
    }

    @Override public void setRemoved() {
        removeFromIndex();
        super.setRemoved();
    }

    @Override public void onChunkUnloaded() {
        removeFromIndex();
        super.onChunkUnloaded();
    }

    private void removeFromIndex() {
        if (level == null || level.isClientSide()) return;
        Set<BlockPos> cells = LOADED_CELLS.get(level);
        if (cells != null) {
            cells.remove(worldPosition);
            if (cells.isEmpty()) LOADED_CELLS.remove(level);
        }
        Map<BlockPos, Long> times = CHUNK_LOAD_GENERATIONS.get(level);
        if (times != null) {
            times.remove(worldPosition);
            if (times.isEmpty()) CHUNK_LOAD_GENERATIONS.remove(level);
        }
    }

    @Override protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        restored = true;
    }

    private boolean hasInterference() {
        Set<BlockPos> cells = LOADED_CELLS.get(level);
        if (cells == null) return false;
        int range = EnergyConfig.range();
        for (BlockPos other : cells) {
            if (!other.equals(worldPosition)
                    && Math.abs((long) other.getX() - worldPosition.getX()) <= range
                    && Math.abs((long) other.getY() - worldPosition.getY()) <= range
                    && Math.abs((long) other.getZ() - worldPosition.getZ()) <= range
                    && level.hasChunkAt(other) && level.getBlockState(other).is(Unendables.PROXIMITY_ENERGY_CELL.get())) return true;
        }
        return false;
    }

    private boolean active() {
        if (level == null || level.isClientSide() || isRemoved() || !AvailabilityConfig.isEnabled(Unendables.PROXIMITY_ENERGY_CELL_ITEM) || hasInterference()) return false;
        int range = EnergyConfig.range();
        return level.players().stream().anyMatch(player -> {
            BlockPos pos = player.blockPosition();
            return player.isAlive() && !player.isSpectator()
                    && Math.abs((long) pos.getX() - worldPosition.getX()) <= range
                    && Math.abs((long) pos.getY() - worldPosition.getY()) <= range
                    && Math.abs((long) pos.getZ() - worldPosition.getZ()) <= range;
        });
    }

    private int available() {
        if (!active()) return 0;
        long tick = level.getGameTime();
        if (budgetTick != tick) { budgetTick = tick; used = 0; }
        return Math.max(0, EnergyConfig.output() - used);
    }

    @Override public int currentOutput() { return active() ? EnergyConfig.output() : 0; }

    private boolean conflictFromRecentlyLoadedChunk() {
        Map<BlockPos, Long> times = CHUNK_LOAD_GENERATIONS.get(level);
        if (times == null) return false;
        int range = EnergyConfig.range();
        for (var entry : times.entrySet()) {
            BlockPos other = entry.getKey();
            if (!other.equals(worldPosition) && entry.getValue() > observedChunkLoadGeneration
                    && Math.abs((long) other.getX() - worldPosition.getX()) <= range
                    && Math.abs((long) other.getY() - worldPosition.getY()) <= range
                    && Math.abs((long) other.getZ() - worldPosition.getZ()) <= range
                    && level.hasChunkAt(other) && level.getBlockState(other).is(Unendables.PROXIMITY_ENERGY_CELL.get())) return true;
        }
        return false;
    }

    public static void tick(Level level, BlockPos pos, BlockState state, ProximityEnergyCellBlockEntity cell) {
        boolean suppressSound = (!cell.effectsInitialized && cell.restored)
                || ((cell.effectsInitialized || cell.restored) && cell.conflictFromRecentlyLoadedChunk());
        cell.interferenceEffects.update(level, pos, cell.hasInterference(), AvailabilityConfig.isEnabled(Unendables.PROXIMITY_ENERGY_CELL_ITEM), EnergyConfig.interferenceEffectInterval(), suppressSound);
        cell.effectsInitialized = true;
        cell.observedChunkLoadGeneration = chunkLoadGeneration;
        boolean active = cell.active();
        if (state.getValue(ProximityEnergyCellBlock.ACTIVE) != active) {
            level.setBlock(pos, state.setValue(ProximityEnergyCellBlock.ACTIVE, active), 3);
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
