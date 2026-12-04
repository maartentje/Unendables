package be.maarten.unendables;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

@EventBusSubscriber(modid = Unendables.MODID)
public final class TrackingEffects {
    private static final int SCAN_INTERVAL = 5;
    private static final Map<ServerPlayer, State> STATES = new WeakHashMap<>();
    private static final class State {
        ResourceKey<Level> dimension;
        final Map<UUID, Long> targets = new HashMap<>();
        TrackingPayload last;
    }
    private TrackingEffects() {}

    private static boolean active(ServerPlayer player) {
        return player.isAlive() && !player.isSpectator() && ActiveModules.collect(player).contains(Unendables.TRACKING_MODULE.get());
    }

    @SubscribeEvent
    public static void onDamage(LivingDamageEvent.Post event) {
        if (event.getInflictedDamage() <= 0 || !ItemConfig.trackingTargets()
                || !(event.getSource().getEntity() instanceof ServerPlayer player)
                || !(event.getSource().getDirectEntity() instanceof ServerPlayer || event.getSource().getDirectEntity() instanceof Projectile)
                || !active(player)) return;
        LivingEntity target = event.getEntity();
        if (!target.isAlive() || target == player || target instanceof Player && !ItemConfig.trackingPlayers()
                || target.level() != player.level() || player.distanceToSqr(target) > (double) ItemConfig.trackingDistance() * ItemConfig.trackingDistance()) return;
        State state = STATES.computeIfAbsent(player, ignored -> new State());
        if (!Objects.equals(state.dimension, player.level().dimension())) { state.targets.clear(); state.dimension = player.level().dimension(); state.last = null; }
        state.targets.put(target.getUUID(), player.level().getGameTime() + ItemConfig.trackingDuration() * 20L);
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.tickCount % SCAN_INTERVAL != 0) return;
        State state = STATES.get(player);
        if (!active(player)) {
            if (state != null) { send(player, state, List.of(), List.of()); STATES.remove(player); }
            return;
        }
        if (state == null) { state = new State(); STATES.put(player, state); }
        if (!Objects.equals(state.dimension, player.level().dimension())) { state.targets.clear(); state.dimension = player.level().dimension(); state.last = null; }
        List<Integer> enemies = new ArrayList<>();
        if (ItemConfig.trackingEnemies()) {
            int radius = ItemConfig.trackingRadius();
            for (LivingEntity entity : player.level().getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(radius))) {
                if (entity.isAlive() && entity instanceof Enemy && !(entity instanceof NeutralMob)
                        && player.distanceToSqr(entity) <= (double) radius * radius) enemies.add(entity.getId());
            }
        }
        List<Integer> targets = new ArrayList<>();
        if (!ItemConfig.trackingTargets()) state.targets.clear();
        int distance = ItemConfig.trackingDistance();
        state.targets.entrySet().removeIf(entry -> {
            var entity = player.level().getEntity(entry.getKey());
            if (!(entity instanceof LivingEntity living) || !living.isAlive() || entity instanceof Player && !ItemConfig.trackingPlayers()
                    || entry.getValue() <= player.level().getGameTime() || player.distanceToSqr(entity) > (double) distance * distance) return true;
            targets.add(entity.getId());
            return false;
        });
        enemies.sort(Integer::compare);
        targets.sort(Integer::compare);
        send(player, state, enemies, targets);
    }

    private static void send(ServerPlayer player, State state, List<Integer> enemies, List<Integer> targets) {
        TrackingPayload next = new TrackingPayload(List.copyOf(enemies), List.copyOf(targets));
        if (!next.equals(state.last)) { state.last = next; PacketDistributor.sendToPlayer(player, next); }
    }
}
