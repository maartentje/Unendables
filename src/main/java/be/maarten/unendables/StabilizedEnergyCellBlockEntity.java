package be.maarten.unendables;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public class StabilizedEnergyCellBlockEntity extends UnstableEnergyCellBlockEntity {
    public StabilizedEnergyCellBlockEntity(BlockPos pos, BlockState state) {
        super(Unendables.STABILIZED_ENERGY_CELL_ENTITY.get(), pos, state, true);
    }
}
