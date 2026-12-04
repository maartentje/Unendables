package be.maarten.unendables;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;

/** Server-side effect timing for a single cell. */
final class EnergyCellEffects {
    private static final int TICKS_PER_SECOND = 20;
    private boolean activeBefore;
    private boolean smokeStarted;
    private long lastEffect;

    void update(Level level, BlockPos pos, boolean active, boolean enabled, int intervalSeconds, boolean suppressSound) {
        if (!(level instanceof ServerLevel server)) return;
        if (!active) {
            activeBefore = false;
            smokeStarted = false;
            return;
        }
        long time = server.getGameTime();
        if (!activeBefore && enabled && intervalSeconds > 0 && !suppressSound) {
            server.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.3F, 1.0F);
        }
        activeBefore = true;
        if (!enabled || intervalSeconds == 0) {
            smokeStarted = false;
        } else if (!smokeStarted || time - lastEffect >= (long) intervalSeconds * TICKS_PER_SECOND) {
            server.sendParticles(ParticleTypes.SMOKE, pos.getX() + 0.5, pos.getY() + 1.1, pos.getZ() + 0.5,
                    5, 0.2, 0.08, 0.2, 0.01);
            lastEffect = time;
            smokeStarted = true;
        }
    }
}
