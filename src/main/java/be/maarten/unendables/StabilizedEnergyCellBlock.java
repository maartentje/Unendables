package be.maarten.unendables;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

public class StabilizedEnergyCellBlock extends UnstableEnergyCellBlock {
    public static final MapCodec<StabilizedEnergyCellBlock> CODEC = simpleCodec(StabilizedEnergyCellBlock::new);

    public StabilizedEnergyCellBlock(Properties properties) { super(properties); }
    @Override protected MapCodec<? extends BaseEntityBlock> codec() { return CODEC; }
    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) { return new StabilizedEnergyCellBlockEntity(pos, state); }
    @Override public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide() ? null : createTickerHelper(type, Unendables.STABILIZED_ENERGY_CELL_ENTITY.get(), UnstableEnergyCellBlockEntity::tick);
    }
}
