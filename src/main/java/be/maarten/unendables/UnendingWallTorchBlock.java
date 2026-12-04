package be.maarten.unendables;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.level.block.WallTorchBlock;

public class UnendingWallTorchBlock extends WallTorchBlock {
    public static final MapCodec<UnendingWallTorchBlock> CODEC = simpleCodec(UnendingWallTorchBlock::new);

    public UnendingWallTorchBlock(Properties properties) { super(ParticleTypes.FLAME, properties); }
    @Override public MapCodec<WallTorchBlock> codec() { return CODEC.xmap(block -> block, block -> (UnendingWallTorchBlock) block); }
}
