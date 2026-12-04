package be.maarten.unendables;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.level.block.TorchBlock;

public class UnendingTorchBlock extends TorchBlock {
    public static final MapCodec<UnendingTorchBlock> CODEC = simpleCodec(UnendingTorchBlock::new);

    public UnendingTorchBlock(Properties properties) { super(ParticleTypes.FLAME, properties); }
    @Override public MapCodec<? extends TorchBlock> codec() { return CODEC; }
}
