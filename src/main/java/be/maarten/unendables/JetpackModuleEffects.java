package be.maarten.unendables;

import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

@EventBusSubscriber(modid = Unendables.MODID)
public final class JetpackModuleEffects {
    // A little more than normal gravity allows a falling player to accelerate upward.
    private static final double THRUST = 0.16;
    private static final double MAX_FALL_SPEED = 3.92;
    private static final Set<ServerPlayer> THRUSTING = Collections.newSetFromMap(new WeakHashMap<>());
    private static final Set<ServerPlayer> WAIT_FOR_RELEASE = Collections.newSetFromMap(new WeakHashMap<>());

    private JetpackModuleEffects() {}

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Pre event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (!player.getLastClientInput().jump()) {
            THRUSTING.remove(player);
            WAIT_FOR_RELEASE.remove(player);
            return;
        }
        if (WAIT_FOR_RELEASE.contains(player)) return;
        if (!player.isAlive() || player.mayFly() || player.isPassenger()
                || player.isInWater() || player.isInLava() || player.onClimbable() || player.isFallFlying()) {
            stopThrust(player);
            return;
        }
        var modules = ActiveModules.collect(player);
        if (!modules.contains(Unendables.JETPACK_MODULE.get()) || modules.contains(Unendables.FLIGHT_MODULE.get())) {
            stopThrust(player);
            return;
        }
        THRUSTING.add(player);

        Vec3 movement = player.getKnownMovement();
        double maximum = ItemConfig.jetpackAscent();
        double currentY = Math.clamp(movement.y, -MAX_FALL_SPEED, maximum);
        double nextY = Math.min(maximum, currentY + THRUST);
        double horizontalSpeed = Math.hypot(movement.x, movement.z);
        double horizontalLimit = ItemConfig.jetpackHorizontal();
        double scale = horizontalSpeed > horizontalLimit ? horizontalLimit / horizontalSpeed : 1.0;
        player.setDeltaMovement(movement.x * scale, nextY, movement.z * scale);
        player.connection.send(new ClientboundSetEntityMotionPacket(player));
        player.connection.resetFlyingTicks();
    }

    private static void stopThrust(ServerPlayer player) {
        if (THRUSTING.remove(player)) WAIT_FOR_RELEASE.add(player);
    }

    @SubscribeEvent
    public static void onDimensionChange(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) stopThrust(player);
    }
}
